// code by jph
package ch.alpine.ascona.crv.clt;

import java.awt.BasicStroke;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Rectangle;

import ch.alpine.ascona.crv.CurveVisualSet;
import ch.alpine.ascony.dis.ManifoldDisplay;
import ch.alpine.ascony.dis.Se2CoveringClothoidDisplay;
import ch.alpine.ascony.ren.AxesRender;
import ch.alpine.ascony.ren.ColorStroke;
import ch.alpine.ascony.ren.ColorStrokeIndexed;
import ch.alpine.ascony.ren.PathRender;
import ch.alpine.bridge.fig.Show;
import ch.alpine.bridge.fig.plt.ListLinePlot;
import ch.alpine.bridge.gfx.GeometricLayer;
import ch.alpine.sophis.ts.ClothoidTransition;
import ch.alpine.sophis.ts.ClothoidTransitionSpace;
import ch.alpine.sophus.clt.Clothoid;
import ch.alpine.sophus.clt.LagrangeQuadraticD;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.TensorMap;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.alg.ConstantArray;
import ch.alpine.tensor.alg.Subdivide;
import ch.alpine.tensor.col.ColorDataIndexed;
import ch.alpine.tensor.col.ColorDataLists;

/** demo compares conventional clothoid approximation with extended winding
 * number clothoid approximation to generate figures in report:
 * 
 * https://github.com/idsc-frazzoli/retina/files/3568308/20190903_appox_clothoids_with_ext_windings.pdf */
class ClothoidComparisonDemo extends ClothoidBaseDemo {
  private static final int WIDTH = 480;
  private static final int HEIGHT = 360;
  private static final ColorDataIndexed COLOR_DATA_INDEXED = ColorDataLists._097.cyclic().deriveWithAlpha(192);

  public ClothoidComparisonDemo() {
    setControlPointsSe2(Tensors.fromString("{{0,0,0}, {3,0,0}}"));
  }

  @Override // from RenderInterface
  public void render(GeometricLayer geometricLayer, Graphics2D graphics) {
    AxesRender.INSTANCE.render(geometricLayer, graphics);
    Tensor control = getGeodesicControlPoints();
    Tensor start = control.get(0);
    Tensor mouse = control.get(1);
    // ---
    ManifoldDisplay manifoldDisplay = Se2CoveringClothoidDisplay.INSTANCE;
    Show show = new Show(ColorDataLists._097.cyclic().deriveWithAlpha(192));
    ColorStrokeIndexed colorStrokeIndexed = new ColorStrokeIndexed(COLOR_DATA_INDEXED, new BasicStroke(1.5f));
    for (ClothoidTransitionSpace clothoidTransitionSpace : ClothoidTransitionSpace.values()) {
      int ordinal = clothoidTransitionSpace.ordinal();
      ColorStroke colorStroke = colorStrokeIndexed.getColorStroke(ordinal);
      {
        graphics.setFont(new Font(Font.MONOSPACED, Font.BOLD, 14));
        graphics.setColor(colorStroke.color());
        graphics.drawString(clothoidTransitionSpace.name(), 0, 24 + ordinal * 14);
      }
      ClothoidTransition clothoidTransition = clothoidTransitionSpace.connect(start, mouse);
      Clothoid clothoid = clothoidTransition.clothoid();
      Tensor points = clothoidTransition.linearized(geometricLayer.pixel2modelFactor(RealScalar.of(5)));
      new PathRender(colorStrokeIndexed.getColorStroke(ordinal), points, false) //
          .render(geometricLayer, graphics);
      // ---
      Tensor tensor = TensorMap.of(manifoldDisplay::point2xy, points);
      CurveVisualSet curveVisualSet = new CurveVisualSet(tensor);
      curveVisualSet.addCurvature(show);
      {
        LagrangeQuadraticD curvature = clothoid.curvature();
        Tensor domain = curveVisualSet.getArcLength1();
        show.add(ListLinePlot.of(domain, ConstantArray.of(curvature.head(), domain.length()))).setLabel("curv.@head");
        show.add(ListLinePlot.of(domain, ConstantArray.of(curvature.tail(), domain.length()))).setLabel("curv.@tail");
        show.add(ListLinePlot.of(domain, Subdivide.of(0.0, 1.0, domain.length() - 1).maps(curvature))).setLabel("curv.@lagrQ");
        show.add(ListLinePlot.of(domain, Subdivide.of(0.0, 1.0, domain.length() - 1).maps(clothoid::addAngle))).setLabel("add angle");
      }
    }
    Dimension canvas_size = geometricComponent().getSize();
    show.render_autoIndent(graphics, new Rectangle(canvas_size.width - WIDTH, 0, WIDTH, HEIGHT));
  }

  static void main() {
    new ClothoidComparisonDemo().runStandalone();
  }
}
