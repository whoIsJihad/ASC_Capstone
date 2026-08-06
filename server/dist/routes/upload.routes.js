"use strict";
Object.defineProperty(exports, "__esModule", { value: true });
exports.uploadRouter = void 0;
const crypto_1 = require("crypto");
const express_1 = require("express");
const env_1 = require("../config/env");
const http_error_1 = require("../lib/http-error");
const supabase_1 = require("../lib/supabase");
const auth_1 = require("../middleware/auth");
const validate_1 = require("../middleware/validate");
const upload_schemas_1 = require("../schemas/upload.schemas");
const auth_2 = require("../types/auth");
exports.uploadRouter = (0, express_1.Router)();
exports.uploadRouter.use(auth_1.authenticate);
exports.uploadRouter.post("/signed-url", (0, auth_1.authorize)(auth_2.ROLE.student), (0, validate_1.validate)(upload_schemas_1.createSignedUploadSchema), async (req, res, next) => {
    try {
        const { file_name, content_type } = upload_schemas_1.createSignedUploadSchema.shape.body.parse(req.body);
        const bucket = req.app.get("supabaseBucket");
        console.log("[upload] signed-url requested", {
            userId: req.user.id,
            bucket,
            file_name,
            content_type
        });
        const safeFileName = file_name
            .trim()
            .replace(/[^a-zA-Z0-9._-]/g, "_")
            .replace(/_+/g, "_");
        const storagePath = `students/${req.user.id}/${(0, crypto_1.randomUUID)()}-${safeFileName}`;
        const { data, error } = await supabase_1.supabase.storage.from(bucket).createSignedUploadUrl(storagePath);
        if (error || !data) {
            console.error("[upload] createSignedUploadUrl failed", error);
            throw new http_error_1.HttpError(500, error?.message || "Failed to create signed upload URL");
        }
        console.log("[upload] signed-url created", {
            path: data.path
        });
        res.status(201).json({
            bucket,
            path: data.path,
            token: data.token,
            signed_url: "signedUrl" in data && typeof data.signedUrl === "string"
                ? data.signedUrl
                : `${env_1.env.SUPABASE_URL.replace(/\/$/, "")}/storage/v1/object/upload/sign/${bucket}/${data.path}?token=${encodeURIComponent(data.token)}`,
            supabase_url: env_1.env.SUPABASE_URL,
            content_type
        });
    }
    catch (error) {
        console.error("[upload] route failed", error);
        next(error);
    }
});
