
package model;

import java.util.List;

public interface IAnalisis {

    List<Double> hitungMovingAverage(
            List<Double> data, int periode);
}
