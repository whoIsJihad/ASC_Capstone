"use strict";
Object.defineProperty(exports, "__esModule", { value: true });
exports.overrideGradeSchema = exports.createSubmissionSchema = void 0;
const zod_1 = require("zod");
const worksheetAssetSchema = zod_1.z.object({
    storage_path: zod_1.z.string().min(1),
    file_name: zod_1.z.string().min(1).optional(),
    inline_data_base64: zod_1.z.string().min(1).optional(),
    public_url: zod_1.z.string().url().optional(),
    mime_type: zod_1.z.string().min(1).optional(),
    page_number: zod_1.z.number().int().positive().optional()
});
const evaluationSchema = zod_1.z.object({
    obtained_marks: zod_1.z.number().int().nonnegative(),
    feedback: zod_1.z.string().optional(),
    confidence: zod_1.z.number().min(0).max(1).optional()
});
exports.createSubmissionSchema = zod_1.z.object({
    body: zod_1.z.object({
        assignment_id: zod_1.z.number().int().positive(),
        answers: zod_1.z
            .array(zod_1.z.object({
            question_id: zod_1.z.number().int().positive(),
            answer_text: zod_1.z.string().min(1)
        }))
            .min(1)
            .optional(),
        worksheet_assets: zod_1.z.array(worksheetAssetSchema).min(1).optional(),
        evaluation: evaluationSchema.optional()
    }).superRefine((value, ctx) => {
        if (!value.answers?.length && !value.worksheet_assets?.length) {
            ctx.addIssue({
                code: zod_1.z.ZodIssueCode.custom,
                message: "Submission must include answers or worksheet assets"
            });
        }
    })
});
exports.overrideGradeSchema = zod_1.z.object({
    body: zod_1.z.object({
        obtained_marks: zod_1.z.number().int().nonnegative(),
        feedback: zod_1.z.string().optional()
    }),
    params: zod_1.z.object({
        id: zod_1.z.coerce.number().int().positive()
    })
});
