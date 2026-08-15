import { createClient } from "@supabase/supabase-js";
import { env } from "../config/env";

// Supabase Realtime expects a WebSocket constructor in Node < 22.
const WebSocket = require("ws");

export const supabase = createClient(env.SUPABASE_URL, env.SUPABASE_SERVICE_ROLE_KEY, {
  auth: {
    autoRefreshToken: false,
    persistSession: false
  },
  realtime: {
    transport: WebSocket
  }
});
