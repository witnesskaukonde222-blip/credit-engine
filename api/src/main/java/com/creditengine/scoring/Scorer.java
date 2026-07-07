package com.creditengine.scoring;

import com.creditengine.domain.FeatureVector;

public interface Scorer {
    double probabilityOfDefault(FeatureVector features);
    int toScore(double probabilityOfDefault);
    String modelVersion();
}
