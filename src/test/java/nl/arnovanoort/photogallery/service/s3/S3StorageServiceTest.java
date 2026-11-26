package nl.arnovanoort.photogallery.service.s3;


import nl.arnovanoort.photogallery.service.StorageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;

import static nl.arnovanoort.photogallery.ObjectMother.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

import nl.arnovanoort.photogallery.model.AlbumImport;
import static org.mockito.Mockito.*;

import java.util.List;

@ExtendWith(MockitoExtension.class)
public class S3StorageServiceTest {

    StorageService storageService;

    @Mock
    S3Client s3Client;

    @BeforeEach
    void setUp() {
        storageService = new S3StorageService(testBucket, s3Client);
    }

    @Test
    void s3StorageService_generatePublicURL_success() throws  Exception{
        String result = storageService.generatePublicURL(testGallery, anAlbum().getName(), aPhoto().getFilename());
        String normalized = result
                .replaceAll("X-Amz-Date=[^&]+", "X-Amz-Date=REDACTED")
                .replaceAll("X-Amz-Credential=[^&]+", "X-Amz-Credential=REDACTED")
                .replaceAll("X-Amz-Signature=[^&]+", "X-Amz-Signature=REDACTED");

        String expected = "https://s3.eu-west-1.amazonaws.com/" + testBucket + "/"
                + testGallery + "/Test%20album%20name/" + aPhoto().getFilename()
                + "?X-Amz-Algorithm=AWS4-HMAC-SHA256"
                + "&X-Amz-Date=REDACTED"
                + "&X-Amz-SignedHeaders=host"
                + "&X-Amz-Credential=REDACTED"
                + "&X-Amz-Expires=3600"
                + "&X-Amz-Signature=REDACTED";

        assertEquals(expected, normalized);
    }

    @Test
    void s3StorageService_listAlbums_success() {
        // 1. Mock response for albums (commonPrefixes)
        ListObjectsV2Response albumsResponse = ListObjectsV2Response.builder()
                .commonPrefixes(
                        CommonPrefix.builder().prefix(testGallery + "/london/").build(),
                        CommonPrefix.builder().prefix(testGallery + "/paris/").build()
                )
                .build();

        // 2. Mock responses for photo's per album
        ListObjectsV2Response londonPhotosResponse = ListObjectsV2Response.builder()
                .contents(
                        S3Object.builder().key(testGallery + "/london/").build(), // folder marker zelf (wordt gefilterd)
                        S3Object.builder().key(testGallery + "/london/towerbridge.png").build(),
                        S3Object.builder().key(testGallery + "/london/londoneye.png").build()
                )
                .build();

        ListObjectsV2Response parisPhotosResponse = ListObjectsV2Response.builder()
                .contents(
                        S3Object.builder().key(testGallery + "/paris/louvre.png").build()
                )
                .build();

        when(s3Client.listObjectsV2(any(ListObjectsV2Request.class)))
                .thenReturn(albumsResponse, londonPhotosResponse, parisPhotosResponse);

        // 4. Uitvoeren
        List<AlbumImport> result = storageService.listAlbums(testGallery);

        // 5. Asserties
        assertEquals(2, result.size());

        AlbumImport london = result.get(0);
        assertEquals("london", london.albumName());
        assertEquals(List.of("towerbridge.png", "londoneye.png"), london.photoName());

        AlbumImport paris = result.get(1);
        assertEquals("paris", paris.albumName());
        assertEquals(List.of("louvre.png"), paris.photoName());
    }

    @Test
    void s3StorageService_listAlbums_emptyGallery() {
        ListObjectsV2Response emptyResponse = ListObjectsV2Response.builder()
                .commonPrefixes(List.of())
                .build();

        when(s3Client.listObjectsV2(any(ListObjectsV2Request.class)))
                .thenReturn(emptyResponse);

        List<AlbumImport> result = storageService.listAlbums(testGallery);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void s3StorageService_uploadPhoto() {
        String key = testGallery + "/" + anAlbum().getName() + "/" + aPhoto().getFilename();
        byte[] bytes = "new file".getBytes();
        var request = PutObjectRequest.builder()
                .bucket(testBucket)
                .key(key)
                .contentType("image/jpeg")
                .build();
        storageService.uploadPhoto(testGallery, testAlbumName, aPhoto().getFilename(), bytes);
        verify(s3Client).putObject(eq(request), any(RequestBody.class));
    }
}
