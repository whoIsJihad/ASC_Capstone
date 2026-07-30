import { z } from "zod";

export const createSignedUploadSchema = z.object({
  body: z.object({
    file_name: z.string().min(1),
    content_type: z.string().min(1)
  })
});