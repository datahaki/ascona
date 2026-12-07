// code by jph
package ch.alpine.ascona.crv.dub;

import ch.alpine.bridge.fig.Show;
import ch.alpine.bridge.fig.ShowManipulate;
import ch.alpine.bridge.fig.plt.DensityPlot;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.sophis.crv.dub.DubinsPath;
import ch.alpine.sophis.crv.dub.DubinsPathComparators;
import ch.alpine.sophis.crv.dub.FixedRadiusDubins;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.api.ScalarBinaryOperator;
import ch.alpine.tensor.col.ColorDataGradients;
import ch.alpine.tensor.opt.nd.CoordinateBoundingBox;
import ch.alpine.tensor.sca.Clips;

@ReflectionMarker
class DubinsPathImages extends ShowManipulate {
  enum DPI implements ScalarBinaryOperator {
    TYPE {
      @Override
      public Scalar apply(Scalar x, Scalar y) {
        Tensor xya = Tensors.of(x, y, ALPHA);
        DubinsPath dubinsPath = FixedRadiusDubins.of(xya, RADIUS).stream().min(DubinsPathComparators.LENGTH).orElseThrow();
        int ordinal = dubinsPath.dubinsType().ordinal();
        return RealScalar.of(ordinal);
      }
    },
    CURVATURE {
      @Override
      public Scalar apply(Scalar x, Scalar y) {
        Tensor xya = Tensors.of(x, y, ALPHA);
        DubinsPath dubinsPath = FixedRadiusDubins.of(xya, RADIUS).stream().min(DubinsPathComparators.LENGTH).orElseThrow();
        int ordinal = dubinsPath.dubinsType().ordinal();
        return dubinsPath.totalCurvature().add(RealScalar.of(ordinal));
      }
    };
  }

  private static final Scalar ALPHA = RealScalar.of(-2.0);
  private static final Scalar RADIUS = RealScalar.of(0.5);
  public DPI dpi = DPI.CURVATURE;

  @Override
  protected Show getShow() {
    CoordinateBoundingBox cbb = CoordinateBoundingBox.of(Clips.absolute(2), Clips.absolute(2));
    Show show = new Show();
    show.add(DensityPlot.of(dpi, cbb, ColorDataGradients.CLASSIC));
    return show;
  }

  static void main() {
    new DubinsPathImages().runStandalone();
  }
}
