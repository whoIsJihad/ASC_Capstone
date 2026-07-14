import { Router } from "express";
import { HttpError } from "../lib/http-error";
import { prisma } from "../lib/prisma";
import { authenticate, authorize } from "../middleware/auth";
import { validate } from "../middleware/validate";
import { assignmentIdParamSchema, createAssignmentSchema } from "../schemas/assignment.schemas";
import { ROLE } from "../types/auth";

export const assignmentRouter = Router();

assignmentRouter.use(authenticate);

assignmentRouter.post("/", authorize(ROLE.teacher), validate(createAssignmentSchema), async (req, res, next) => {
  try {
    const { title, description, total_marks, questions } = createAssignmentSchema.shape.body.parse(req.body);

    const assignment = await prisma.assignment.create({
      data: {
        teacher_id: req.user!.id,
        title,
        description,
        total_marks,
        questions: {
          create: questions
        }
      },
      include: {
        questions: true
      }
    });

    res.status(201).json(assignment);
  } catch (error) {
    next(error);
  }
});

assignmentRouter.get("/", async (req, res, next) => {
  try {
    const whereClause = req.user!.role === ROLE.teacher ? { teacher_id: req.user!.id } : undefined;

    const assignments = await prisma.assignment.findMany({
      where: whereClause,
      include: {
        questions: true
      },
      orderBy: { created_at: "desc" }
    });

    res.status(200).json(assignments);
  } catch (error) {
    next(error);
  }
});

assignmentRouter.get("/:id", validate(assignmentIdParamSchema), async (req, res, next) => {
  try {
    const id = Number(req.params.id);

    const assignment = await prisma.assignment.findUnique({
      where: { id },
      include: {
        questions: true,
        teacher: {
          select: {
            id: true,
            email: true
          }
        }
      }
    });

    if (!assignment) {
      throw new HttpError(404, "Assignment not found");
    }

    if (req.user!.role === ROLE.teacher && assignment.teacher_id !== req.user!.id) {
      throw new HttpError(403, "Forbidden");
    }

    res.status(200).json(assignment);
  } catch (error) {
    next(error);
  }
});
