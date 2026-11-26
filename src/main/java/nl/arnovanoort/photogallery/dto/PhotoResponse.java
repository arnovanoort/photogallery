package nl.arnovanoort.photogallery.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import nl.arnovanoort.photogallery.model.Photo;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PhotoResponse {
    private String photoId;
    private LocalDateTime date;
    private String publicLink;

    public static PhotoResponse fromPhoto(Photo photo) {
        return PhotoResponse.builder()
                .photoId(photo.getPhotoId())
                .date(photo.getDate())
                .publicLink(photo.getPublicLink())
                .build();
    }
}
