package com.imedisync.isyncwave.common.FFT;

import android.util.Log;

import androidx.core.content.ContextCompat;

import com.github.mikephil.charting.data.Entry;

import org.jtransforms.fft.DoubleFFT_1D;

import java.io.BufferedReader;
import java.util.ArrayList;
import java.util.List;

public class FrequencySimpleScanner {
    private double[] window;

    public FrequencySimpleScanner() {
        window = null;
    }

    /** extract the dominant frequency from 16bit PCM data.
     * @param sampleData an array containing the raw 16bit PCM data.
     * @param sampleRate the sample rate (in HZ) of sampleData
     * @return an approximation of the dominant frequency in sampleData
     */
    public ArrayList<Float>  extractFrequency(List<Entry> sampleData, int sampleRate) {
        ArrayList<Float> mReturnValue = new ArrayList<>();
        /* sampleData + zero padding */
        DoubleFFT_1D fft = new DoubleFFT_1D(sampleData.size() + 24 * sampleData.size());
        double[] a = new double[(sampleData.size() + 24 * sampleData.size()) * 2];

        System.arraycopy(applyWindow(sampleData), 0, a, 0, sampleData.size());
        fft.realForward(a);

        /* find the peak magnitude and it's index */
        double maxMag = Double.NEGATIVE_INFINITY;
        int maxInd = -1;

        double[] mag = new double[a.length / 2];
        for(int i = 0; i < a.length / 2; ++i) {
            double re  = a[2*i];
            double im  = a[2*i+1];
            mag[i] = Math.sqrt(re * re + im * im);

            if(mag[i] > maxMag) {
                maxMag = mag[i];
                maxInd = i;
            }
        }

        mReturnValue.add(0, (float) (sampleRate * maxInd / (a.length / 2)));   //freq
//        mReturnValue.add(1, (float) mag[maxInd]/(sampleData.size()/2));   //volt
        /* calculate the frequency */
        return mReturnValue;
    }

    /** build a Hamming window filter for samples of a given size
     * See http://www.labbookpages.co.uk/audio/firWindowing.html#windows
     * @param size the sample size for which the filter will be created
     */
    private void buildHammWindow(int size) {
        if(window != null && window.length == size) {
            return;
        }
        window = new double[size];
        for(int i = 0; i < size; ++i) {
            window[i] = .54 - .46 * Math.cos(2 * Math.PI * i / (size - 1.0));
        }
    }

    /** apply a Hamming window filter to raw input data
     * @param input an array containing unfiltered input data
     * @return a double array containing the filtered data
     */
    private double[] applyWindow(List<Entry> input) {
        double[] res = new double[input.size()];

        buildHammWindow(input.size());
        for(int i = 0; i < input.size(); ++i) {
            res[i] = (double)input.get(i).getY() * window[i];
        }
        return res;
    }



}