// code by jph
package ch.alpine.ascona.aurora;

import java.awt.image.BufferedImage;
import java.util.concurrent.CancellationException;

import javax.imageio.ImageIO;

import ch.alpine.ascona.ref.GokartPosVelParam;
import ch.alpine.bridge.fig.Show;
import ch.alpine.bridge.fig.ShowManipulate;
import ch.alpine.bridge.fig.plt.DensityPlot;
import ch.alpine.bridge.math.Meshgrid;
import ch.alpine.bridge.math.SI;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.bridge.util.Fuse;
import ch.alpine.extern.HomeDirectory;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.alg.Rescale;
import ch.alpine.tensor.alg.Transpose;
import ch.alpine.tensor.api.ScalarBinaryOperator;
import ch.alpine.tensor.col.ColorDataGradients;
import ch.alpine.tensor.io.ImageFormat;
import ch.alpine.tensor.opt.nd.CoordinateBoundingBox;
import ch.alpine.tensor.sca.exp.Log;

@ReflectionMarker
class HermiteShow extends ShowManipulate {
  public HermiteArrays hermiteArrays = HermiteArrays.H1;
  public final GokartPosVelParam gokartPosVelParam = new GokartPosVelParam();
  public Integer levels = 6;
  public Integer limit = 10;
  public Integer subdiv = 4;
  public Boolean proxy = false;
  public TSFs tsfs = TSFs.VECTOR_1_NORM;
  public Boolean useLog = false;
  public ColorDataGradients cdg = ColorDataGradients.ALPINE;
  public Scalar renderTimeGoal = SI.SECONDS.equipWithUnit(0.2);
  public Boolean maxFit = false;
  public Integer width = 50;
  public Integer height = 50;
  public Boolean transpose = true;
  public transient Fuse snapshot = Fuse.init();

  @Override
  protected Show getShow() {
    HermiteRefine hermiteRefine = //
        new HermiteRefine(hermiteArrays, gokartPosVelParam.string, levels, limit, subdiv);
    CoordinateBoundingBox cbb = hermiteArrays.cbb();
    ScalarBinaryOperator pre = proxy //
        ? (p1, p2) -> tsfs.normonly(hermiteRefine.deltas(p1, p2))
        : (p1, p2) -> tsfs.curvature(hermiteRefine.result(p1, p2));
    ScalarBinaryOperator sbo = useLog //
        ? (p1, p2) -> Log.FUNCTION.apply(pre.apply(p1, p2))
        : pre;
    DensityPlot densityPlot = DensityPlot.of(sbo, cbb, cdg);
    densityPlot.setPlotPoints(10);
    densityPlot.setRenderTimeTarget(renderTimeGoal);
    Show show = new Show();
    show.add(densityPlot);
    if (maxFit)
      show.setAspectRatioMaxFit();
    if (snapshot.getAndClear())
      computeImage(sbo);
    return show;
  }

  void computeImage(ScalarBinaryOperator sbo) {
    new Thread(new Runnable() {
      @Override
      public void run() {
        IO.println("computing image");
        Meshgrid meshgrid = new Meshgrid(hermiteArrays.cbb(), width, height);
        Tensor image = meshgrid.image(true, sbo);
        if (transpose)
          image = Transpose.of(image);
        BufferedImage bufferedImage = ImageFormat.of(Rescale.of(image).maps(cdg));
        try {
          ImageIO.write(bufferedImage, "png", HomeDirectory.Pictures.resolve(hermiteArrays + "_" + System.nanoTime() + ".png").toFile());
          IO.println("stored image");
        } catch (CancellationException ignored) {
          // Request was cancelled before completion.
        } catch (Exception exception) {
          // append("[Error: " + exception.getMessage() + "]\n", base);
          exception.printStackTrace();
        }
      }
    }).start();
  }

  static void main() {
    new HermiteShow().runStandalone();
  }
}
