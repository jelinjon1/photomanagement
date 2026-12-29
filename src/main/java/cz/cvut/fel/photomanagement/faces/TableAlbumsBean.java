package cz.cvut.fel.photomanagement.faces;

import cz.cvut.fel.photomanagement.entities.Album;
import cz.cvut.fel.photomanagement.entities.AlbumPhoto;
import cz.cvut.fel.photomanagement.entities.Photo;
import cz.cvut.fel.photomanagement.faces.model.AlbumPhotoCollection;
import cz.cvut.fel.photomanagement.faces.util.CyclicIterator;
import cz.cvut.fel.photomanagement.services.AlbumDatabaseService;
import cz.cvut.fel.photomanagement.services.FileManager;
import cz.cvut.fel.photomanagement.services.PhotoDatabaseService;
import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.context.FacesContext;
import jakarta.faces.model.DataModel;
import jakarta.faces.model.ListDataModel;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * A bean that feeds data regarding Albums to Faces, handles user input from albums.xhtml and albums-detail.xhtml.
 *
 * @author jelinjon
 */
@Named(value = "tableAlbumsBean")
@SessionScoped
public class TableAlbumsBean implements Serializable {

    private static final long serialVersionUID = 1L;
    @EJB
    private AlbumDatabaseService albumDatabaseService;
    @EJB
    private PhotoDatabaseService photoDatabaseService;
    @Inject
    private FileManager fileLoader;
    private String photosDirectoryPath;

    private DataModel<Album> albumsDataModel;
    private Album selectedAlbum = null;
    private Long selectedAlbumId = 0L;
    private Long lastSelectedAlbumId = -1L;
    private String selectedAlbumParameter = null;
    private CyclicIterator iterator = null;
    private DataModel<AlbumPhotoCollection> importanceCollections;
    private int importanceThreshold = 5;
    private Integer importanceIgnore = null;
    private long deletingAlbumId = 0;
    private long deletingPhotoId = 0;
    private int activeIndex = 0; //index v ramci rating view fotek v selected albu
    private static final Logger log = Logger.getLogger(TableAlbumsBean.class.getName());

    private int importanceMin = 0;
    private int importanceMax = 10;
    private List<AlbumPhoto> slideshowPhotos = null; //cache for slideshow

    public TableAlbumsBean() {
    }
    
    @PostConstruct
    public void initDB() {
        refreshAlbums();
        photosDirectoryPath = fileLoader.getPhotosDirectoryPath();
    }

    public List<AlbumPhoto> getSlideshowPhotos() {
        if (slideshowPhotos == null) {
            applyImportanceFilter();
        }
        return slideshowPhotos;
    }

    public void applyImportanceFilter() {
        slideshowPhotos = selectedAlbum.getPhotos().stream()
                .filter(p -> p.getImportance() >= importanceMin && p.getImportance() <= importanceMax)
                .collect(Collectors.toList());
    }

    public void rateCurrentPhoto() {
        Map<String, String> params = FacesContext.getCurrentInstance()
                .getExternalContext()
                .getRequestParameterMap();

        int index = Integer.parseInt(params.get("index"));
        int rating = Integer.parseInt(params.get("rating"));


        List<AlbumPhoto> photos = selectedAlbum.getPhotos();

        if (index < 0 || index >= photos.size()) {
            return;
        }

        AlbumPhoto ap = photos.get(index);
        Photo photo = ap.getPhoto();

        log.info(() -> "RATING photo "
                + photo.toString() + ", with rating " + rating);

        photo.setRating(rating);
        photoDatabaseService.savePhoto(photo);
    }

    public void changeActiveIndex() {
        Map<String, String> params = FacesContext.getCurrentInstance()
                .getExternalContext()
                .getRequestParameterMap();

        this.activeIndex = Integer.parseInt(params.get("index"));
    }

    public void downloadAlbum() {
        try {
            List<AlbumPhoto> photos = selectedAlbum.getPhotos();
            if (photos.isEmpty()) {
                log.log(Level.INFO, "No photos found for album: " + selectedAlbum.getName());
                return;
            }

            FacesContext facesContext = FacesContext.getCurrentInstance();
            HttpServletResponse response = (HttpServletResponse) facesContext.getExternalContext().getResponse();
            response.setHeader("Content-Disposition", "attachment; filename=\"" + selectedAlbum.getName() + ".zip\"");
            response.setContentType("application/zip");

            ZipOutputStream zos = new ZipOutputStream(response.getOutputStream());

            for (AlbumPhoto photo : photos) {
                String filePath = photosDirectoryPath + photo.getPhoto().getRelativePathFromRoot();
                File file = new File(filePath);
                if (file.exists()) {
                    addToZip(file, zos);
                }
            }

            zos.close();
            facesContext.responseComplete();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void addToZip(File file, ZipOutputStream zos) throws IOException {
        FileInputStream fis = new FileInputStream(file);
        ZipEntry zipEntry = new ZipEntry(file.getName());
        zos.putNextEntry(zipEntry);

        byte[] buffer = new byte[1024];
        int length;
        while ((length = fis.read(buffer)) > 0) {
            zos.write(buffer, 0, length);
        }

        zos.closeEntry();
        fis.close();
    }

    // sort album photos into appropriate AlbumPhotoCollections
    // init value from rating in AlbumPhoto.Photo.rating
    public void sortAlbumPhotos() {
        List<AlbumPhoto> allAlbumPhotos = selectedAlbum.getPhotos();
        List<AlbumPhotoCollection> allCollections = new ArrayList<>();
        AlbumPhotoCollection temp = null;
        for (AlbumPhoto photo : allAlbumPhotos) {
            if (this.importanceIgnore != null && photo.getImportance() < this.importanceIgnore) {
                continue;
            }

            // low imp photo scenario
            if (photo.getImportance() < importanceThreshold) {
                //if current collection contains 3 photos - create a new one
                // if collection isnt initiated or is of high importance, (add to list) and create new one
                if (temp == null || !temp.isLowImportance() || temp.getSize() == 3) {
                    // add current high importance collection / full low importance collection to all collections before creating a new one
                    if (temp != null) {
                        allCollections.add(temp);
                    }
                    temp = new AlbumPhotoCollection(true);
                    temp.addPhoto(photo);
                } else {
                    temp.addPhoto(photo);
                }
            } else {
                // if collection isnt initiated or is of low importance, (add to list) and create new one
                if (temp == null || temp.isLowImportance()) {
                    if (temp != null) {
                        allCollections.add(temp);
                    }
                    temp = new AlbumPhotoCollection(false);
                    temp.addPhoto(photo);
                } else {
                    temp.addPhoto(photo);
                }
            }
        }
        if (!allCollections.contains(temp)) {
            allCollections.add(temp);
        }

        this.importanceCollections = new ListDataModel<>(allCollections);
    }

    public void updateAlbumPhoto(int albumPhotoId) {
        AlbumPhoto albumPhoto = importanceCollections
                .getRowData()
                .getPhotos()
                .stream()
                .filter(a -> a.getId() == albumPhotoId)
                .findFirst()
                .get();
        albumDatabaseService.update(albumPhoto.getAlbum());
        sortAlbumPhotos();
    }

    public void deletePhoto(AlbumPhoto photo) {
        selectedAlbum.deleteAlbumPhoto(photo);
        albumDatabaseService.update(selectedAlbum);
    }

    /**
     * Load bookmarkable detail page data.
     */
    public void loadSelectedAlbum() {
        Album newAlbum = albumDatabaseService.findAlbumById(selectedAlbumId);
        if (!Objects.equals(selectedAlbumId, lastSelectedAlbumId)) {
            selectedAlbum = newAlbum;
            lastSelectedAlbumId = selectedAlbumId;
            this.iterator = new CyclicIterator(selectedAlbum.getPhotos());
            sortAlbumPhotos();
            slideshowPhotos = null;
        }
    }

    public void refreshAlbums() {
        this.albumsDataModel = new ListDataModel<>(new ArrayList<>(
                albumDatabaseService
                        .listAllAlbums()
                        .stream().sorted((o1, o2) -> o1.getCreated().compareTo(o2.getCreated()))
                        .collect(Collectors.toList())
        ));
    }

    public DataModel<Album> getAlbumsDataModel() {
        return albumsDataModel;
    }

    public void selectAlbum() {
        selectedAlbum = albumsDataModel.getRowData();
        slideshowPhotos = null;
    }

    public void deleteAlbum() {
        deletingAlbumId = 0;
        selectedAlbum = albumsDataModel.getRowData();
        slideshowPhotos = null;
        albumDatabaseService.deleteAlbum(selectedAlbum.getId());
        this.refreshAlbums();
    }

    public void clearSelectedAlbum() {
        selectedAlbum = null;
        slideshowPhotos = null;
    }

    public Album getSelectedAlbum() {
        return selectedAlbum;
    }

    public void setSelectedAlbum(Album selectedAlbum) {
        this.selectedAlbum = selectedAlbum;
        slideshowPhotos = null;
    }

    public String getSelectedAlbumParameter() {
        return selectedAlbumParameter;
    }

    public void setSelectedAlbumParameter(String selectedAlbumParameter) {
        this.selectedAlbumParameter = selectedAlbumParameter;
    }

    public String createAlbum() {
        this.selectedAlbum = null;
        slideshowPhotos = null;
        return "albums-new.xhtml?faces-redirect=true";
    }

    public CyclicIterator getIterator() {
        return iterator;
    }

    public void setIterator(CyclicIterator iterator) {
        this.iterator = iterator;
    }

    public DataModel<AlbumPhotoCollection> getImportanceCollections() {
        return importanceCollections;
    }

    public void setImportanceCollections(DataModel<AlbumPhotoCollection> importanceCollections) {
        this.importanceCollections = importanceCollections;
    }

    public int getImportanceThreshold() {
        return importanceThreshold;
    }

    public void setImportanceThreshold(int importanceThreshold) {
        this.importanceThreshold = importanceThreshold;
    }

    public long getDeletingAlbumId() {
        return deletingAlbumId;
    }

    public void setDeletingAlbumId(long deletingAlbumId) {
        this.deletingAlbumId = deletingAlbumId;
    }

    public Integer getImportanceIgnore() {
        return importanceIgnore;
    }

    public void setImportanceIgnore(Integer importanceIgnore) {
        this.importanceIgnore = importanceIgnore;
    }

    public Long getSelectedAlbumId() {
        return selectedAlbumId;
    }

    public void setSelectedAlbumId(Long selectedAlbumId) {
        this.selectedAlbumId = selectedAlbumId;
    }

    public long getDeletingPhotoId() {
        return deletingPhotoId;
    }

    public void setDeletingPhotoId(long deletingPhotoId) {
        this.deletingPhotoId = deletingPhotoId;
    }

    public void setAlbumDatabaseService(AlbumDatabaseService albumDatabaseService) {
        this.albumDatabaseService = albumDatabaseService;
    }

    public int getImportanceMin() {
        return importanceMin;
    }

    public void setImportanceMin(int importanceMin) {
        this.importanceMin = importanceMin;
    }

    public int getImportanceMax() {
        return importanceMax;
    }

    public void setImportanceMax(int importanceMax) {
        this.importanceMax = importanceMax;
    }
}
