"use strict";
Object.defineProperty(exports, "__esModule", { value: true });
exports.authenticate = authenticate;
exports.authorize = authorize;
const http_error_1 = require("../lib/http-error");
const jwt_1 = require("../utils/jwt");
function authenticate(req, _res, next) {
    const authHeader = req.header("authorization");
    if (!authHeader?.startsWith("Bearer ")) {
        next(new http_error_1.HttpError(401, "Missing or invalid authorization header"));
        return;
    }
    const token = authHeader.slice(7);
    try {
        const payload = (0, jwt_1.verifyAccessToken)(token);
        req.user = {
            id: Number(payload.sub),
            role: payload.role
        };
        next();
    }
    catch {
        next(new http_error_1.HttpError(401, "Invalid or expired token"));
    }
}
function authorize(...roles) {
    return (req, _res, next) => {
        if (!req.user) {
            next(new http_error_1.HttpError(401, "Unauthenticated request"));
            return;
        }
        if (!roles.includes(req.user.role)) {
            next(new http_error_1.HttpError(403, "Forbidden"));
            return;
        }
        next();
    };
}
