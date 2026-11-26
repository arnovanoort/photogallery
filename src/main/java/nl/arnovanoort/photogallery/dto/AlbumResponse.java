package nl.arnovanoort.photogallery.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import nl.arnovanoort.photogallery.model.Album;
import nl.arnovanoort.photogallery.model.AlbumWithPhotos;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AlbumResponse {
    private String gallery;
    private String albumId;
    private String name;
    private LocalDate date;
    private List<PhotoResponse> photos;


    public static AlbumResponse fromAlbumWithPhotos(AlbumWithPhotos albumWithPhotos){
        Album album = albumWithPhotos.getAlbum();
        return AlbumResponse.builder()
                .gallery(album.getGallery())
                .name(album.getName())
                .albumId(album.getAlbumId())
                .date(album.getDate())
                .photos(albumWithPhotos.getPhotos().stream()
                        .map(PhotoResponse::fromPhoto).toList()
                )
                .build();
    }
}
