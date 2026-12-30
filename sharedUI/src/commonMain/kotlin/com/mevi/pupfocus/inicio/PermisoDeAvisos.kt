package com.mevi.pupfocus.inicio

import androidx.compose.runtime.Composable

/** Devuelve la acción que abre la pregunta del teléfono. alResponder llega con permiso o sin él. */
@Composable
expect fun pedirPermisoDeAvisos(alResponder: () -> Unit): () -> Unit
