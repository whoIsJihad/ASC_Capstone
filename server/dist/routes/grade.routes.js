"use strict";
Object.defineProperty(exports, "__esModule", { value: true });
exports.gradeRouter = void 0;
const express_1 = require("express");
const http_error_1 = require("../lib/http-error");
const prisma_1 = require("../lib/prisma");
const auth_1 = require("../middleware/auth");
const validate_1 = require("../middleware/validate");
const submission_schemas_1 = require("../schemas/submission.schemas");
const auth_2 = require("../types/auth");
exports.gradeRouter = (0, express_1.Router)();
exports.gradeRouter.use(auth_1.authenticate);
exports.gradeRouter.get("/me", (0, auth_1.authorize)(auth_2.ROLE.student), async (req, res, next) => {
    try {
        const grades = await prisma_1.prisma.grade.findMany({
            where: { student_id: req.user.id },
            include: {
                assignment: true,
                submission: true
            },
            orderBy: {
                graded_at: "desc"
            }
        });
        res.status(200).json(grades);
    }
    catch (error) {
        next(error);
    }
});
exports.gradeRouter.get("/assignment/:assignmentId", (0, auth_1.authorize)(auth_2.ROLE.teacher), async (req, res, next) => {
    try {
        const assignmentId = Number(req.params.assignmentId);
        const assignment = await prisma_1.prisma.assignment.findUnique({ where: { id: assignmentId } });
        if (!assignment) {
            throw new http_error_1.HttpError(404, "Assignment not found");
        }
        if (assignment.teacher_id !== req.user.id) {
            throw new http_error_1.HttpError(403, "Forbidden");
        }
        const grades = await prisma_1.prisma.grade.findMany({
            where: { assignment_id: assignmentId },
            include: {
                student: {
                    select: {
                        id: true,
                        email: true
                    }
                }
            },
            orderBy: {
                graded_at: "desc"
            }
        });
        res.status(200).json(grades);
    }
    catch (error) {
        next(error);
    }
});
exports.gradeRouter.patch("/:id/override", (0, auth_1.authorize)(auth_2.ROLE.teacher), (0, validate_1.validate)(submission_schemas_1.overrideGradeSchema), async (req, res, next) => {
    try {
        const { obtained_marks, feedback } = submission_schemas_1.overrideGradeSchema.shape.body.parse(req.body);
        const gradeId = Number(req.params.id);
        const grade = await prisma_1.prisma.grade.findUnique({
            where: { id: gradeId },
            include: {
                assignment: true
            }
        });
        if (!grade) {
            throw new http_error_1.HttpError(404, "Grade not found");
        }
        if (grade.assignment.teacher_id !== req.user.id) {
            throw new http_error_1.HttpError(403, "Forbidden");
        }
        if (obtained_marks > grade.assignment.total_marks) {
            throw new http_error_1.HttpError(400, "Obtained marks cannot exceed assignment total marks");
        }
        const updatedGrade = await prisma_1.prisma.grade.update({
            where: { id: gradeId },
            data: {
                obtained_marks,
                feedback,
                graded_by: "teacher_override",
                confidence: null
            }
        });
        res.status(200).json(updatedGrade);
    }
    catch (error) {
        next(error);
    }
});
