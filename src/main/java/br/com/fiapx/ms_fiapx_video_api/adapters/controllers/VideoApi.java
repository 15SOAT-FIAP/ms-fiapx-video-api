package br.com.fiapx.ms_fiapx_video_api.adapters.controllers;

import br.com.fiapx.ms_fiapx_video_api.adapters.controllers.dto.CreateVideoRequest;
import br.com.fiapx.ms_fiapx_video_api.adapters.controllers.dto.CreateVideoResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@Tag(name = "API de Vídeos")
public interface VideoApi {

    @Operation(
            summary = "Criar um vídeo e obter a URL de upload",
            description = "Registra o vídeo e devolve uma URL temporária. Envie o arquivo direto para essa URL, "
                    + "com o método e os cabeçalhos de `upload`. Formatos aceitos: MP4, MOV, AVI e MKV.")
    @ApiResponse(responseCode = "201", description = "Vídeo criado, aguardando o upload")
    @ApiResponse(responseCode = "400", description = "Nome, formato ou tamanho do vídeo inválido",
            content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "500", description = "Erro interno, nenhum vídeo foi criado",
            content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                    schema = @Schema(implementation = ProblemDetail.class)))
    @PostMapping
    ResponseEntity<CreateVideoResponse> create(@RequestBody CreateVideoRequest request);
}
