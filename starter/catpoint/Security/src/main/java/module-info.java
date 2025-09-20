module Security {

    // Required dependencies
    requires com.google.gson;
    requires com.google.common;
    requires org.slf4j;
    requires Image;
    requires java.desktop;
    requires java.prefs;
    requires org.mockito;
    requires com.miglayout.swing;
    requires static org.mockito.junit.jupiter;

    // Required for Mockito
    opens com.udacity.catpoint.service to org.mockito;

    opens com.udacity.catpoint.data to com.google.gson;


    exports com.udacity.catpoint.service;

}


