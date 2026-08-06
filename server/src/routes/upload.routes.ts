import { randomUUID } from "crypto";
import { Router } from "express";
import { env } from "../config/env";
import { HttpError } from "../lib/http-error";
import { supabase } from "../lib/supabase";
import { authenticate, authorize } from "../middleware/auth";
import { validate } from "../middleware/validate";
import { createSignedUploadSchema } from "../schemas/upload.schemas";
import { ROLE } from "../types/auth";

export const uploadRouter = Router();

uploadRouter.use(authenticate);

uploadRouter.post("/signed-url", authorize(ROLE.student), validate(createSignedUploadSchema), async (req, res, next) => {
  try {
    const { file_name, content_type } = createSignedUploadSchema.shape.body.parse(req.body);
    const bucket = req.app.get("supabaseBucket") as string;
    console.log("[upload] signed-url requested", {
      userId: req.user!.id,
      bucket,
      file_name,
      content_type
    });
    const safeFileName = file_name
      .trim()
      .replace(/[^a-zA-Z0-9._-]/g, "_")
      .replace(/_+/g, "_");
    const storagePath = `students/${req.user!.id}/${randomUUID()}-${safeFileName}`;

    const { data, error } = await supabase.storage.from(bucket).createSignedUploadUrl(storagePath);

    if (error || !data) {
      console.error("[upload] createSignedUploadUrl failed", error);
      throw new HttpError(500, error?.message || "Failed to create signed upload URL");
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
        : `${env.SUPABASE_URL.replace(/\/$/, "")}/storage/v1/object/upload/sign/${bucket}/${data.path}?token=${encodeURIComponent(data.token)}`,
      supabase_url: env.SUPABASE_URL,
      content_type
    });
  } catch (error) {
    console.error("[upload] route failed", error);
    next(error);
  }
});
