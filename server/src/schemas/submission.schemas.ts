import { z } from "zod";

const worksheetAssetSchema = z.object({
  storage_path: z.string().min(1),
  file_name: z.string().min(1).optional(),
  inline_data_base64: z.string().min(1).optional(),
  public_url: z.string().url().optional(),
  mime_type: z.string().min(1).optional(),
  page_number: z.number().int().positive().optional()
});

const evaluationSchema = z.object({
  obtained_marks: z.number().int().nonnegative(),
  feedback: z.string().optional(),
  confidence: z.number().min(0).max(1).optional()
});

export const createSubmissionSchema = z.object({
  body: z.object({
    assignment_id: z.number().int().positive(),
    answers: z
      .array(
        z.object({
          question_id: z.number().int().positive(),
          answer_text: z.string().min(1)
        })
      )
      .min(1)
      .optional(),
    worksheet_assets: z.array(worksheetAssetSchema).min(1).optional(),
    evaluation: evaluationSchema.optional()
  }).superRefine((value, ctx) => {
    if (!value.answers?.length && !value.worksheet_assets?.length) {
      ctx.addIssue({
        code: z.ZodIssueCode.custom,
        message: "Submission must include answers or worksheet assets"
      });
    }
  })
});

export const overrideGradeSchema = z.object({
  body: z.object({
    obtained_marks: z.number().int().nonnegative(),
    feedback: z.string().optional()
  }),
  params: z.object({
    id: z.coerce.number().int().positive()
  })
});
