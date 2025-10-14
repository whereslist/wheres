package com.wheres.api.upload.application.dto;

/**
 * Contexto para o upload de um arquivo, definindo sua localização estruturada.
 *
 * @param entityType O tipo da entidade (ex: "persons", "events").
 * @param entityId   O ID único da entidade.
 * @param fileCategory A categoria do arquivo (ex: "profile-photos", "gallery").
 */
public record UploadContext(
        String entityType,
        String entityId,
        String fileCategory
) {
}
