

package com.kisotis.app.audio;

public interface AudioDataListener {

    void onAudioDataAvailable(short[] audioData);

    void onAudioError(String errorMessage);

}
