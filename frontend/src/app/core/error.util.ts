import { HttpErrorResponse } from '@angular/common/http';

/** Convierte el ApiError del backend (o un error de red) en un texto para mostrar al usuario. */
export function errorMessage(err: unknown): string {
  if (err instanceof HttpErrorResponse) {
    if (err.status === 0) {
      return 'No se pudo conectar con el servidor. ¿Está corriendo el backend?';
    }
    const body = err.error;
    if (body && body.fieldErrors) {
      return Object.values(body.fieldErrors as Record<string, string>).join('. ');
    }
    if (body && body.message) {
      return body.message as string;
    }
    return `Error ${err.status}`;
  }
  return 'Ocurrió un error inesperado';
}
