"use strict";
Object.defineProperty(exports, "__esModule", { value: true });
exports.createSignedUploadSchema = void 0;
const zod_1 = require("zod");
exports.createSignedUploadSchema = zod_1.z.object({
    body: zod_1.z.object({
        file_name: zod_1.z.string().min(1),
        content_type: zod_1.z.string().min(1)
    })
});
