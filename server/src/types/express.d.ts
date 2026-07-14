import type { Role } from "./auth";

declare global {
  namespace Express {
    interface UserContext {
      id: number;
      role: Role;
    }

    interface Request {
      user?: UserContext;
    }
  }
}

export {};
