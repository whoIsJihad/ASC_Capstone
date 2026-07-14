import { z } from "zod";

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
