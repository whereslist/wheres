package com.wheres.api.upload.domain.gateway;

import com.wheres.api.upload.application.dto.FileInput;
import com.wheres.api.upload.application.dto.UploadContext;

import java.time.Duration;

public interface StorageGateway {

    /**
     * Salva um arquivo em um armazenamento persistente.
     *
     * @param fileInput O arquivo a ser salvo, em formato agnóstico.
     * @param context   O contexto do upload (ex: ID do dono, tipo de pasta).
     * @return O caminho relativo/chave única do arquivo salvo (ex: "user-123/photos/random-name.jpg").
     */
    String uploadFile(FileInput fileInput, UploadContext context);

    /**
     * Deleta um arquivo com base no seu caminho relativo/chave.
     *
     * @param filePath O caminho do arquivo a ser deletado.
     */
    void deleteFile(String filePath);

    /**
     * Gera uma URL de acesso temporário e seguro para um arquivo privado.
     *
     * @param filePath         O caminho do arquivo no armazenamento.
     * @param validityDuration Por quanto tempo a URL será válida.
     * @return Uma URL assinada e temporária.
     */
    String generateTemporaryAccessUrl(String filePath, Duration validityDuration);
}