package nl.arnovanoort.photogallery.model;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record AlbumImport(String albumName, List<String> photoName){
    public Album toAlbum(String gallery, Clock clock){
        String albumId = UUID.randomUUID().toString();
        return Album.builder()
                .gallery(gallery)
                .albumId(albumId)
                .name(albumName)
                .date(LocalDate.now(clock))
                .build();
    }

    public List<PhotoWithoutLink> toPhotos(String albumId, Clock clock) {
        return photoName.stream().map(name -> {
            String photoId = UUID.randomUUID().toString();
            return PhotoWithoutLink.builder()
                    .albumId(albumId)
                    .photoId(photoId)
                    .filename(name)
                    .date(LocalDateTime.now(clock))
                    .build();
        }).toList();
    }
}
