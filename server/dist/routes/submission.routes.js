"use strict";
Object.defineProperty(exports, "__esModule", { value: true });
exports.submissionRouter = void 0;
const express_1 = require("express");
const http_error_1 = require("../lib/http-error");
const prisma_1 = require("../lib/prisma");
const auth_1 = require("../middleware/auth");
const validate_1 = require("../middleware/validate");
const submission_schemas_1 = require("../schemas/submission.schemas");
const grading_service_1 = require("../services/grading.service");
const auth_2 = require("../types/auth");
exports.submissionRouter = (0, express_1.Router)();
exports.submissionRouter.use(auth_1.authenticate);
exports.submissionRouter.post("/", (0, auth_1.authorize)(auth_2.ROLE.student), (0, validate_1.validate)(submission_schemas_1.createSubmissionSchema), async (req, res, next) => {
    try {
        const { assignment_id, answers, worksheet_assets, evaluation } = submission_schemas_1.createSubmissionSchema.shape.body.parse(req.body);
        console.log("[submission] create requested", {
            userId: req.user.id,
            assignment_id,
            worksheetAssetCount: worksheet_assets?.length ?? 0,
            answerCount: answers?.length ?? 0,
            hasEvaluation: Boolean(evaluation)
        });
        const submittedAnswers = answers ?? [];
        if (!submittedAnswers.length && !worksheet_assets?.length) {
            throw new http_error_1.HttpError(400, "Submission must include worksheet assets or answers");
        }
        const assignment = await prisma_1.prisma.assignment.findUnique({
            where: { id: assignment_id },
            include: { questions: true }
        });
        if (!assignment) {
            throw new http_error_1.HttpError(404, "Assignment not found");
        }
        if (submittedAnswers.length > 0) {
            const questionIdSet = new Set(assignment.questions.map((question) => question.id));
            const hasInvalidQuestion = submittedAnswers.some((answer) => !questionIdSet.has(answer.question_id));
            if (hasInvalidQuestion) {
                throw new http_error_1.HttpError(400, "Submission contains invalid question ids");
            }
        }
        const shouldGradeNow = Boolean(evaluation || submittedAnswers.length > 0);
        const graded = evaluation
            ? {
                obtainedMarks: evaluation.obtained_marks,
                confidence: evaluation.confidence ?? 1,
                feedback: evaluation.feedback ?? "",
                source: "local_model"
            }
            : submittedAnswers.length > 0
                ? (0, grading_service_1.gradeSubmission)(assignment.questions, submittedAnswers.map((answer) => ({
                    questionId: answer.question_id,
                    answerText: answer.answer_text
                })))
                : null;
        const submission = await prisma_1.prisma.submission.create({
            data: {
                assignment_id,
                student_id: req.user.id,
                status: shouldGradeNow ? "GRADED" : "PENDING",
                worksheet_assets: worksheet_assets ?? undefined,
                answers: submittedAnswers.length
                    ? {
                        create: submittedAnswers.map((answer) => ({
                            question_id: answer.question_id,
                            answer_text: answer.answer_text
                        }))
                    }
                    : undefined
            },
            include: {
                answers: true
            }
        });
        const grade = !graded
            ? null
            : await prisma_1.prisma.grade.create({
                data: {
                    assignment_id,
                    submission_id: submission.id,
                    student_id: req.user.id,
                    obtained_marks: graded.obtainedMarks,
                    feedback: graded.feedback || null,
                    confidence: graded.confidence,
                    graded_by: graded.source
                }
            });
        const result = { submission, grade };
        console.log("[submission] created", {
            submissionId: result.submission.id,
            gradeId: result.grade?.id ?? null
        });
        res.status(201).json(result);
    }
    catch (error) {
        console.error("[submission] route failed", error);
        next(error);
    }
});
exports.submissionRouter.get("/me", (0, auth_1.authorize)(auth_2.ROLE.student), async (req, res, next) => {
    try {
        const submissions = await prisma_1.prisma.submission.findMany({
            where: { student_id: req.user.id },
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
    }
    catch (error) {
        next(error);
    }
});
exports.submissionRouter.get("/assignment/:assignmentId", (0, auth_1.authorize)(auth_2.ROLE.teacher), async (req, res, next) => {
    try {
        const assignmentId = Number(req.params.assignmentId);
        const assignment = await prisma_1.prisma.assignment.findUnique({
            where: { id: assignmentId }
        });
        if (!assignment) {
            throw new http_error_1.HttpError(404, "Assignment not found");
        }
        if (assignment.teacher_id !== req.user.id) {
            throw new http_error_1.HttpError(403, "Forbidden");
        }
        const submissions = await prisma_1.prisma.submission.findMany({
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
    }
    catch (error) {
        next(error);
    }
});
