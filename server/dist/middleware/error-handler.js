"use strict";
Object.defineProperty(exports, "__esModule", { value: true });
exports.errorHandler = errorHandler;
const zod_1 = require("zod");
const http_error_1 = require("../lib/http-error");
function isPrismaUniqueConstraintError(err) {
    if (!err || typeof err !== "object") {
        return false;
    }
    const code = "code" in err ? err.code : undefined;
    return code === "P2002";
}
function errorHandler(err, _req, res, _next) {
    if (err instanceof http_error_1.HttpError) {
        res.status(err.statusCode).json({ error: err.message });
        return;
    }
    if (err instanceof zod_1.ZodError) {
        res.status(400).json({
            error: "Validation failed",
            issues: err.issues
        });
        return;
    }
    if (isPrismaUniqueConstraintError(err)) {
        res.status(409).json({ error: "Duplicate value violates unique constraint" });
        return;
    }
    console.error(err);
    res.status(500).json({ error: "Internal server error" });
}
