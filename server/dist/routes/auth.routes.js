"use strict";
var __importDefault = (this && this.__importDefault) || function (mod) {
    return (mod && mod.__esModule) ? mod : { "default": mod };
};
Object.defineProperty(exports, "__esModule", { value: true });
exports.authRouter = void 0;
const bcrypt_1 = __importDefault(require("bcrypt"));
const express_1 = require("express");
const express_rate_limit_1 = __importDefault(require("express-rate-limit"));
const env_1 = require("../config/env");
const http_error_1 = require("../lib/http-error");
const prisma_1 = require("../lib/prisma");
const validate_1 = require("../middleware/validate");
const auth_schemas_1 = require("../schemas/auth.schemas");
const auth_1 = require("../types/auth");
const jwt_1 = require("../utils/jwt");
exports.authRouter = (0, express_1.Router)();
const loginLimiter = (0, express_rate_limit_1.default)({
    windowMs: 15 * 60 * 1000,
    max: 10,
    standardHeaders: true,
    legacyHeaders: false,
    message: { error: "Too many login attempts. Try again later." }
});
exports.authRouter.post("/register", (0, validate_1.validate)(auth_schemas_1.registerSchema), async (req, res, next) => {
    try {
        const { email, password, role } = auth_schemas_1.registerSchema.shape.body.parse(req.body);
        const normalizedEmail = email.trim().toLowerCase();
        const existingUser = await prisma_1.prisma.user.findFirst({
            where: {
                email: {
                    equals: normalizedEmail,
                    mode: "insensitive"
                }
            }
        });
        if (!env_1.env.STUDENT_SELF_REGISTER && role === auth_1.ROLE.student) {
            throw new http_error_1.HttpError(403, "Student self registration is disabled");
        }
        if (existingUser) {
            throw new http_error_1.HttpError(409, "An account with this email already exists");
        }
        const passwordHash = await bcrypt_1.default.hash(password, 10);
        const user = await prisma_1.prisma.user.create({
            data: {
                email: normalizedEmail,
                password_hash: passwordHash,
                role
            }
        });
        const token = (0, jwt_1.signAccessToken)(user.id, user.role);
        res.status(201).json({
            user: {
                id: user.id,
                email: user.email,
                role: user.role
            },
            token
        });
    }
    catch (error) {
        next(error);
    }
});
exports.authRouter.post("/login", loginLimiter, (0, validate_1.validate)(auth_schemas_1.loginSchema), async (req, res, next) => {
    try {
        const { email, password } = auth_schemas_1.loginSchema.shape.body.parse(req.body);
        const normalizedEmail = email.trim().toLowerCase();
        const user = await prisma_1.prisma.user.findFirst({
            where: {
                email: {
                    equals: normalizedEmail,
                    mode: "insensitive"
                }
            }
        });
        if (!user) {
            throw new http_error_1.HttpError(401, "Invalid credentials");
        }
        const isValid = await bcrypt_1.default.compare(password, user.password_hash);
        if (!isValid) {
            throw new http_error_1.HttpError(401, "Invalid credentials");
        }
        const token = (0, jwt_1.signAccessToken)(user.id, user.role);
        res.status(200).json({
            user: {
                id: user.id,
                email: user.email,
                role: user.role
            },
            token
        });
    }
    catch (error) {
        next(error);
    }
});
