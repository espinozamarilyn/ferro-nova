// Tipos de usuario derivados de los modelos generados desde OpenAPI.
import type { ResponseUserData } from '../../api-generated/models/response-user-data';

export type UserData = ResponseUserData;
export type UserRole = NonNullable<ResponseUserData['role']>;
