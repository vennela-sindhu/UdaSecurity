package com.udacity.catpoint.image;

import java.awt.image.BufferedImage;

public interface ImageServiceInterface {
    boolean imageContainsCat(BufferedImage image, float confidenceThreshold);
}
