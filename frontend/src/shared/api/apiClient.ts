import createClient from 'openapi-fetch';
import { HttpError } from './httpClient';
import type { paths } from './generated/schema';

const API_BASE = import.meta.env.VITE_API_BASE_URL ?? '/api';

export const apiClient = createClient<paths>({
  baseUrl: API_BASE,
});

interface ProblemDetailLike {
  title?: string | null;
  detail?: string | null;
}

function extractErrorMessage(error: unknown, response: Response): string {
  if (typeof error === 'object' && error !== null) {
    const problem = error as ProblemDetailLike;
    if (typeof problem.detail === 'string' && problem.detail.trim().length > 0) {
      return problem.detail;
    }
    if (typeof problem.title === 'string' && problem.title.trim().length > 0) {
      return problem.title;
    }
  }
  if (typeof error === 'string' && error.trim().length > 0) {
    return error;
  }
  return response.statusText || `HTTP ${response.status}`;
}

export function unwrapResponse<T>(result: {
  data?: T;
  error?: unknown;
  response: Response;
}): T {
  if (result.error !== undefined || !result.response.ok) {
    throw new HttpError(result.response.status, extractErrorMessage(result.error, result.response));
  }
  return result.data as T;
}
