// code by jph
package ch.alpine.ascona.aurora;

import ch.alpine.ascona.ref.GokartPosVelParam;
import ch.alpine.bridge.fig.Show;
import ch.alpine.bridge.fig.ShowManipulate;
import ch.alpine.bridge.fig.plt.DensityPlot;
import ch.alpine.bridge.math.SI;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.col.ColorDataGradients;
import ch.alpine.tensor.qty.Quantity;

@ReflectionMarker
class HermiteShow extends ShowManipulate {
  public final GokartPosVelParam gokartPosVelParam = new GokartPosVelParam();
  public Scalar period = Quantity.of(1, "s");
  public Integer levels = 4;
  public ColorDataGradients cdg = ColorDataGradients.ALPINE;

  @Override
  protected Show getShow() {
    Hermite1ArrayShow hermite1ArrayShow = //
        new Hermite1ArrayShow(gokartPosVelParam.string, period, levels);
    DensityPlot densityPlot = DensityPlot.of(hermite1ArrayShow, Hermite1ArrayShow.CBB, cdg);
    densityPlot.setPlotPoints(10);
    densityPlot.setRenderTimeTarget(SI.SECONDS.equipWithUnit(0.5));
    Show show = new Show();
    show.add(densityPlot);
    show.setAspectRatioMaxFit();
    return show;
  }

  static void main() {
    new HermiteShow().runStandalone();
  }
}
