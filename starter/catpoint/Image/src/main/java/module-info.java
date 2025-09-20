module Image {

    requires org.slf4j;
    requires software.amazon.awssdk.auth;
    requires software.amazon.awssdk.core;
    requires java.desktop;
    requires software.amazon.awssdk.regions;
    requires software.amazon.awssdk.services.rekognition;
    requires org.mockito;
    requires com.miglayout.swing;

    exports com.udacity.catpoint.image;

}

