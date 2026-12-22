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

@ReflectionMarker
class HermiteShow extends ShowManipulate {
  public final GokartPosVelParam gokartPosVelParam = new GokartPosVelParam();
  public TSFs tsfs = TSFs.VECTOR_1_NORM;
  public Integer levels = 4;
  public Integer limit = 1000;
  public ColorDataGradients cdg = ColorDataGradients.ALPINE;
  public Scalar renderTimeGoal = SI.SECONDS.equipWithUnit(0.2);
  public Boolean maxFit = false;

  @Override
  protected Show getShow() {
    Hermite1ArrayShow hermite1ArrayShow = //
        new Hermite1ArrayShow(gokartPosVelParam.string, levels, limit, tsfs.tsf);
    DensityPlot densityPlot = DensityPlot.of(hermite1ArrayShow, Hermite1ArrayShow.CBB, cdg);
    densityPlot.setPlotPoints(10);
    densityPlot.setRenderTimeTarget(renderTimeGoal);
    Show show = new Show();
    show.add(densityPlot);
    if (maxFit)
      show.setAspectRatioMaxFit();
    return show;
  }

  static void main() {
    new HermiteShow().runStandalone();
  }
}
