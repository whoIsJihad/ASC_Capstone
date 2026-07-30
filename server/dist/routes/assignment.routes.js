"use strict";
Object.defineProperty(exports, "__esModule", { value: true });
exports.assignmentRouter = void 0;
const express_1 = require("express");
const http_error_1 = require("../lib/http-error");
const prisma_1 = require("../lib/prisma");
const auth_1 = require("../middleware/auth");
const validate_1 = require("../middleware/validate");
const assignment_schemas_1 = require("../schemas/assignment.schemas");
const auth_2 = require("../types/auth");
exports.assignmentRouter = (0, express_1.Router)();
exports.assignmentRouter.use(auth_1.authenticate);
exports.assignmentRouter.post("/", (0, auth_1.authorize)(auth_2.ROLE.teacher), (0, validate_1.validate)(assignment_schemas_1.createAssignmentSchema), async (req, res, next) => {
    try {
        const { title, description, total_marks, questions } = assignment_schemas_1.createAssignmentSchema.shape.body.parse(req.body);
        const assignment = await prisma_1.prisma.assignment.create({
            data: {
                teacher_id: req.user.id,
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
    }
    catch (error) {
        next(error);
    }
});
exports.assignmentRouter.get("/", async (req, res, next) => {
    try {
        const whereClause = req.user.role === auth_2.ROLE.teacher ? { teacher_id: req.user.id } : undefined;
        const assignments = await prisma_1.prisma.assignment.findMany({
            where: whereClause,
            include: {
                questions: true
            },
            orderBy: { created_at: "desc" }
        });
        res.status(200).json(assignments);
    }
    catch (error) {
        next(error);
    }
});
exports.assignmentRouter.get("/:id", (0, validate_1.validate)(assignment_schemas_1.assignmentIdParamSchema), async (req, res, next) => {
    try {
        const id = Number(req.params.id);
        const assignment = await prisma_1.prisma.assignment.findUnique({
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
            throw new http_error_1.HttpError(404, "Assignment not found");
        }
        if (req.user.role === auth_2.ROLE.teacher && assignment.teacher_id !== req.user.id) {
            throw new http_error_1.HttpError(403, "Forbidden");
        }
        res.status(200).json(assignment);
    }
    catch (error) {
        next(error);
    }
});
