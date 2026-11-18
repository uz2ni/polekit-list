/**
 * 공통 응답 타입 (docs/02-api-design.md 2장).
 *
 * 성공: { success: true, data: T }   — 값이 없으면 data: null
 * 실패: { success: false, error: { code, message, fields? } }
 *
 * API별 data 타입은 백엔드 OpenAPI 명세에서 생성한다 (npm run gen:api → src/types/openapi.d.ts).
 */
export type ApiResponse<T> = ApiSuccess<T> | ApiFailure

export interface ApiSuccess<T> {
  success: true
  data: T
}

export interface ApiFailure {
  success: false
  error: ApiError
}

export interface ApiError {
  code: ErrorCode
  message: string
  /** 입력값 검증 실패(VALIDATION_ERROR)일 때만 */
  fields?: FieldError[]
}

export interface FieldError {
  field: string
  reason: string
}

/** 백엔드 ErrorCode enum과 동일하게 유지한다 */
export type ErrorCode =
  | 'VALIDATION_ERROR'
  | 'FUTURE_DATE'
  | 'FORBIDDEN_WORD'
  | 'PASSWORD_MISMATCH'
  | 'LOGIN_FAILED'
  | 'TOKEN_EXPIRED'
  | 'TOKEN_INVALID'
  | 'REFRESH_TOKEN_INVALID'
  | 'CARD_NOT_FOUND'
  | 'RECORD_NOT_FOUND'
  | 'DUPLICATE_EMAIL'
  | 'DUPLICATE_NICKNAME'
  | 'DUPLICATE_CARD'
  | 'ACCESS_DENIED'
  | 'NOT_FOUND'
  | 'METHOD_NOT_ALLOWED'
  | 'INTERNAL_ERROR'

export type Difficulty = 'INTRO' | 'BASIC' | 'MID' | 'HIGH'
export type PracticeResult = 'SUCCESS' | 'PARTIAL' | 'FAIL'
