import bcrypt from "bcrypt";
import { Router } from "express";
import rateLimit from "express-rate-limit";
import { env } from "../config/env";
import { HttpError } from "../lib/http-error";
import { prisma } from "../lib/prisma";
import { validate } from "../middleware/validate";
import { loginSchema, registerSchema } from "../schemas/auth.schemas";
import { ROLE } from "../types/auth";
import { signAccessToken } from "../utils/jwt";

export const authRouter = Router();

const loginLimiter = rateLimit({
  windowMs: 15 * 60 * 1000,
  max: 10,
  standardHeaders: true,
  legacyHeaders: false,
  message: { error: "Too many login attempts. Try again later." }
});

authRouter.post("/register", validate(registerSchema), async (req, res, next) => {
  try {
    const { email, password, role } = registerSchema.shape.body.parse(req.body);
    const normalizedEmail = email.trim().toLowerCase();

    const existingUser = await prisma.user.findFirst({
      where: {
        email: {
          equals: normalizedEmail,
          mode: "insensitive"
        }
      }
    });

    if (!env.STUDENT_SELF_REGISTER && role === ROLE.student) {
      throw new HttpError(403, "Student self registration is disabled");
    }

    if (existingUser) {
      throw new HttpError(409, "An account with this email already exists");
    }

    const passwordHash = await bcrypt.hash(password, 10);

    const user = await prisma.user.create({
      data: {
        email: normalizedEmail,
        password_hash: passwordHash,
        role
      }
    });

    const token = signAccessToken(user.id, user.role);

    res.status(201).json({
      user: {
        id: user.id,
        email: user.email,
        role: user.role
      },
      token
    });
  } catch (error) {
    next(error);
  }
});

authRouter.post("/login", loginLimiter, validate(loginSchema), async (req, res, next) => {
  try {
    const { email, password } = loginSchema.shape.body.parse(req.body);
    const normalizedEmail = email.trim().toLowerCase();

    const user = await prisma.user.findFirst({
      where: {
        email: {
          equals: normalizedEmail,
          mode: "insensitive"
        }
      }
    });
    if (!user) {
      throw new HttpError(401, "Invalid credentials");
    }

    const isValid = await bcrypt.compare(password, user.password_hash);
    if (!isValid) {
      throw new HttpError(401, "Invalid credentials");
    }

    const token = signAccessToken(user.id, user.role);

    res.status(200).json({
      user: {
        id: user.id,
        email: user.email,
        role: user.role
      },
      token
    });
  } catch (error) {
    next(error);
  }
});
