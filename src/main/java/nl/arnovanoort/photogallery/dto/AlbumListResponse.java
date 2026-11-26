package nl.arnovanoort.photogallery.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import nl.arnovanoort.photogallery.model.Album;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AlbumListResponse {
    private String name;
    private String id;
    private LocalDate date;

    public static AlbumListResponse fromAlbum(Album album){
        return AlbumListResponse.builder()
                .name(album.getName())
                .id(album.getAlbumId())
                .date(album.getDate())
                .build();
    }

    public Album toAlbum(String galleryName) {
        return Album.builder()
                .gallery(galleryName)
                .name(this.getName())
                .albumId(this.getId())
                .date(this.getDate())
                .build();
    }
}

