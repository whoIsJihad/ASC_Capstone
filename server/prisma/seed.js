const bcrypt = require("bcrypt");
const { PrismaClient } = require("@prisma/client");

const prisma = new PrismaClient();

async function main() {
  const teacherEmail = "teacher.demo@studentside.app";
  const studentEmail = "student.demo@studentside.app";
  const passwordHash = await bcrypt.hash("password123", 10);

  const teacher = await prisma.user.upsert({
    where: { email: teacherEmail },
    update: {
      password_hash: passwordHash,
      role: "teacher"
    },
    create: {
      email: teacherEmail,
      password_hash: passwordHash,
      role: "teacher"
    }
  });

  await prisma.user.upsert({
    where: { email: studentEmail },
    update: {
      password_hash: passwordHash,
      role: "student"
    },
    create: {
      email: studentEmail,
      password_hash: passwordHash,
      role: "student"
    }
  });

  const existingWorksheet = await prisma.assignment.findFirst({
    where: {
      teacher_id: teacher.id,
      title: "Worksheet 1: Algebra Practice"
    }
  });

  if (!existingWorksheet) {
    await prisma.assignment.create({
      data: {
        teacher_id: teacher.id,
        title: "Worksheet 1: Algebra Practice",
        description: "Solve the questions on paper, then open this worksheet in the app and scan your written answers.",
        total_marks: 20,
        questions: {
          create: [
            {
              question_text: "Simplify: 3x + 5x - 2",
              marks: 5,
              question_type: "short_answer",
              model_answer: "8x - 2",
              rubric: "Award full marks for correct simplification."
            },
            {
              question_text: "Solve: 2x + 6 = 14",
              marks: 5,
              question_type: "short_answer",
              model_answer: "x = 4",
              rubric: "Method and final answer should both be correct."
            },
            {
              question_text: "Factorize: x^2 + 5x + 6",
              marks: 5,
              question_type: "short_answer",
              model_answer: "(x + 2)(x + 3)",
              rubric: "Full marks for correct factorization."
            },
            {
              question_text: "Explain in one sentence what a variable represents in algebra.",
              marks: 5,
              question_type: "essay",
              model_answer: "A variable is a symbol, usually a letter, that stands for an unknown or changeable value.",
              rubric: "Credit clear understanding even if wording differs."
            }
          ]
        }
      }
    });
  }

  const existingWorksheetTwo = await prisma.assignment.findFirst({
    where: {
      teacher_id: teacher.id,
      title: "Worksheet 2: Geometry Review"
    }
  });

  if (!existingWorksheetTwo) {
    await prisma.assignment.create({
      data: {
        teacher_id: teacher.id,
        title: "Worksheet 2: Geometry Review",
        description: "Hand-solve each problem and upload a photo of your worksheet.",
        total_marks: 15,
        questions: {
          create: [
            {
              question_text: "What is the sum of the interior angles of a triangle?",
              marks: 5,
              question_type: "short_answer",
              model_answer: "180 degrees",
              rubric: "Accept 180 or 180 degrees."
            },
            {
              question_text: "Find the area of a rectangle with length 8 cm and width 3 cm.",
              marks: 5,
              question_type: "short_answer",
              model_answer: "24 cm^2",
              rubric: "Method may be implicit if answer is correct."
            },
            {
              question_text: "Name one real-life object shaped like a cylinder.",
              marks: 5,
              question_type: "essay",
              model_answer: "Examples include a soda can, pipe, or candle.",
              rubric: "Accept any valid everyday cylinder example."
            }
          ]
        }
      }
    });
  }

  console.log("Seed complete.");
  console.log(`Teacher login: ${teacherEmail} / password123`);
  console.log(`Student login: ${studentEmail} / password123`);
}

main()
  .catch((error) => {
    console.error("Seed failed", error);
    process.exit(1);
  })
  .finally(async () => {
    await prisma.$disconnect();
  });
