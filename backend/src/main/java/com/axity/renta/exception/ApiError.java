package com.axity.renta.exception;

import java.util.Map;

/** Formato único de error que recibe el frontend. */
public record ApiError(String timestamp, int status, String error, String message, Map<String, String> fieldErrors) {
}
