import type { Prisma } from "@prisma/client";
import { Router } from "express";
import { HttpError } from "../lib/http-error";
import { prisma } from "../lib/prisma";
import { authenticate, authorize } from "../middleware/auth";
import { validate } from "../middleware/validate";
import { createSubmissionSchema } from "../schemas/submission.schemas";
import { gradeSubmission } from "../services/grading.service";
import { ROLE } from "../types/auth";

export const submissionRouter = Router();

submissionRouter.use(authenticate);

submissionRouter.post("/", authorize(ROLE.student), validate(createSubmissionSchema), async (req, res, next) => {
  try {
    const { assignment_id, answers } = createSubmissionSchema.shape.body.parse(req.body);

    const assignment = await prisma.assignment.findUnique({
      where: { id: assignment_id },
      include: { questions: true }
    });

    if (!assignment) {
      throw new HttpError(404, "Assignment not found");
    }

    const questionIdSet = new Set(assignment.questions.map((question: { id: number }) => question.id));
    const hasInvalidQuestion = answers.some((answer) => !questionIdSet.has(answer.question_id));

    if (hasInvalidQuestion) {
      throw new HttpError(400, "Submission contains invalid question ids");
    }

    const graded = gradeSubmission(
      assignment.questions,
      answers.map((answer) => ({
        questionId: answer.question_id,
        answerText: answer.answer_text
      }))
    );

    const result = await prisma.$transaction(async (tx: Prisma.TransactionClient) => {
      const submission = await tx.submission.create({
        data: {
          assignment_id,
          student_id: req.user!.id,
          answers: {
            create: answers.map((answer) => ({
              question_id: answer.question_id,
              answer_text: answer.answer_text
            }))
          }
        },
        include: {
          answers: true
        }
      });

      const grade = await tx.grade.create({
        data: {
          assignment_id,
          submission_id: submission.id,
          student_id: req.user!.id,
          obtained_marks: graded.obtainedMarks,
          feedback: graded.feedback,
          confidence: graded.confidence,
          graded_by: graded.source
        }
      });

      return { submission, grade };
    });

    res.status(201).json(result);
  } catch (error) {
    next(error);
  }
});

submissionRouter.get("/me", authorize(ROLE.student), async (req, res, next) => {
  try {
    const submissions = await prisma.submission.findMany({
      where: { student_id: req.user!.id },
      include: {
        assignment: true,
        answers: true,
        grades: true
      },
      orderBy: {
        submitted_at: "desc"
      }
    });

    res.status(200).json(submissions);
  } catch (error) {
    next(error);
  }
});

submissionRouter.get("/assignment/:assignmentId", authorize(ROLE.teacher), async (req, res, next) => {
  try {
    const assignmentId = Number(req.params.assignmentId);

    const assignment = await prisma.assignment.findUnique({
      where: { id: assignmentId }
    });

    if (!assignment) {
      throw new HttpError(404, "Assignment not found");
    }

    if (assignment.teacher_id !== req.user!.id) {
      throw new HttpError(403, "Forbidden");
    }

    const submissions = await prisma.submission.findMany({
      where: { assignment_id: assignmentId },
      include: {
        student: {
          select: {
            id: true,
            email: true
          }
        },
        answers: true,
        grades: true
      },
      orderBy: {
        submitted_at: "desc"
      }
    });

    res.status(200).json(submissions);
  } catch (error) {
    next(error);
  }
});
