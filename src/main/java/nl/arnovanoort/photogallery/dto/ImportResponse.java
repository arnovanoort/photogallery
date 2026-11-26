package nl.arnovanoort.photogallery.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import nl.arnovanoort.photogallery.model.ImportResult;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImportResponse {
    private String galleryName;
    private List<String> albumNames;

    public static ImportResponse fromImportResult(ImportResult importResult){
        return ImportResponse
                .builder()
                .galleryName(importResult.getGalleryName())
                .albumNames(importResult.getAlbumNames())
                .build();
    }
}
