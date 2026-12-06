// code by jph
package ch.alpine.ascona.crv;

import ch.alpine.bridge.fig.Show;
import ch.alpine.bridge.fig.Showable;
import ch.alpine.bridge.fig.plt.ListLinePlot;
import ch.alpine.sophis.crv.d2.Curvature2D;
import ch.alpine.sophus.lie.so2.ArcTan2D;
import ch.alpine.sophus.lie.so2.So2;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.TensorMap;
import ch.alpine.tensor.alg.Accumulate;
import ch.alpine.tensor.alg.Differences;
import ch.alpine.tensor.alg.Drop;
import ch.alpine.tensor.alg.FoldList;
import ch.alpine.tensor.nrm.Vector2Norm;
import ch.alpine.tensor.red.Times;

public class CurveVisualSet {
  private final Tensor differences;
  private final Tensor differencesNorm;
  private final Tensor curvature;
  private final Tensor arcLength0;
  private final Tensor arcLength1;

  /** @param points {{x1, y1}, {x2, y2}, ..., {xn, yn}} */
  public CurveVisualSet(Tensor points) {
    differences = Differences.of(points);
    differencesNorm = TensorMap.of(Vector2Norm::of, differences);
    curvature = Curvature2D.INSTANCE.string(points);
    arcLength0 = Accumulate.of(differencesNorm);
    arcLength1 = FoldList.of(Tensor::add, RealScalar.ZERO, differencesNorm);
  }

  public void addCurvature(Show show) {
    show.add(ListLinePlot.of(getArcLength1(), curvature));
  }

  public void addCurvatureD(Show show) {
    Tensor der = Times.of(Differences.of(curvature), differencesNorm.maps(Scalar::reciprocal));
    show.add(ListLinePlot.of(Drop.TAIL.of(arcLength1, 1), der));
  }

  public void addArcTan(Show show, Tensor refined) {
    Tensor arcTan2D = TensorMap.of(ArcTan2D::of, differences);
    Tensor extract = refined.get(Tensor.ALL, 2).extract(0, arcTan2D.length());
    Showable showable = show.add(ListLinePlot.of(arcLength0, arcTan2D.subtract(extract).maps(So2.MOD)));
    showable.setLabel("arcTan[dx, dy] - phase");
  }

  public Tensor getArcLength1() {
    return arcLength1;
  }
}
