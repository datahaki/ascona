// code by jph
package ch.alpine.ascona.euclid.gbc;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Path2D;
import java.util.Collection;

import ch.alpine.ascony.api.LogWeightings;
import ch.alpine.ascony.dis.ManifoldDisplays;
import ch.alpine.ascony.ren.ColorStroke;
import ch.alpine.ascony.ren.PathRender;
import ch.alpine.ascony.win.ControlPointType;
import ch.alpine.ascony.win.ControlPointsDemo;
import ch.alpine.bridge.gfx.GeometricLayer;
import ch.alpine.bridge.ref.ann.FieldSelectionArray;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.sophis.dv.Biinvariants;
import ch.alpine.sophis.dv.Kriging;
import ch.alpine.sophis.dv.Sedarim;
import ch.alpine.sophis.var.InversePowerVariogram;
import ch.alpine.sophus.api.Manifold;
import ch.alpine.sophus.lie.se2.Se2Matrix;
import ch.alpine.tensor.Rational;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.alg.Join;
import ch.alpine.tensor.alg.Reverse;
import ch.alpine.tensor.alg.Sort;
import ch.alpine.tensor.alg.Transpose;
import ch.alpine.tensor.col.ColorDataGradients;
import ch.alpine.tensor.mat.DiagonalMatrix;
import ch.alpine.tensor.sca.Abs;

// TODO DEMO behaves counter intuitively!?
class R1KrigingDemo extends ControlPointsDemo {
  @ReflectionMarker
  static class Param {
    public LogWeightings logWeightings = LogWeightings.WEIGHTING;
    public Biinvariants biinvariants = Biinvariants.METRIC;
    public Boolean type = false;
    @FieldSelectionArray({ "30", "40", "50", "75", "100", "150", "200", "250" })
    public Integer resolution = 40;
    public ColorDataGradients cdg = ColorDataGradients.PARULA;
  }

  private final Param param;

  public R1KrigingDemo() {
    this(new Param());
  }

  public R1KrigingDemo(Param param) {
    super(param);
    this.param = param;
    // ---
    setControlPointsSe2(Tensors.fromString("{{0, 0, 0}, {1, 1, 1}, {2, 2, 0}}"));
  }

  @Override
  protected Collection<ManifoldDisplays> permitted_manifoldDisplays() {
    return ManifoldDisplays.R2_ONLY;
  }

  @Override
  public ControlPointType controlPointType() {
    return ControlPointType.SCATTERED;
  }

  @Override
  public void render(GeometricLayer geometricLayer, Graphics2D graphics) {
    Tensor control = Sort.of(getControlPointsSe2());
    if (1 < control.length()) {
      Tensor support = control.get(Tensor.ALL, 0);
      Tensor funceva = control.get(Tensor.ALL, 1);
      Tensor cvarian = control.get(Tensor.ALL, 2).multiply(Rational.HALF).maps(Abs.FUNCTION);
      // ---
      graphics.setColor(new Color(0, 128, 128));
      Scalar IND = RealScalar.of(0.1);
      for (int index = 0; index < support.length(); ++index) {
        geometricLayer.pushMatrix(Se2Matrix.translation(control.get(index)));
        Scalar v = cvarian.Get(index);
        graphics.draw(geometricLayer.toLine2D(Tensor.wrap(v.zero(), v), Tensor.wrap(v.zero(), v.negate())));
        graphics.draw(geometricLayer.toLine2D(Tensor.wrap(IND, v), Tensor.wrap(IND.negate(), v)));
        graphics.draw(geometricLayer.toLine2D(Tensor.wrap(IND, v.negate()), Tensor.wrap(IND.negate(), v.negate())));
        geometricLayer.popMatrix();
      }
      // ---
      Tensor sequence = support.maps(Tensors::of);
      Tensor covariance = DiagonalMatrix.sparse(cvarian);
      Manifold manifold = manifoldDisplay().manifold();
      Sedarim sedarim = param.logWeightings.sedarim(param.biinvariants.ofSafe(manifold), InversePowerVariogram.of(2), sequence);
      // Sedarim sedarim = operator(sequence);
      try {
        // TODO this crashes gloriously
        Kriging kriging = Kriging.regression(sedarim, sequence, funceva, covariance);
        // ---
        Tensor domain = StaticHelper.domain(getControlPointsSe2());
        Tensor result = Tensor.of(domain.stream().map(Tensors::of).map(kriging::estimate), domain.length());
        Tensor errors = Tensor.of(domain.stream().map(Tensors::of).map(kriging::variance), domain.length());
        // ---
        Path2D path2d = geometricLayer.toPath2D(Join.of( //
            Transpose.of(Tensors.of(domain, result.add(errors))), //
            Reverse.of(Transpose.of(Tensors.of(domain, result.subtract(errors))))));
        graphics.setColor(new Color(128, 128, 128, 32));
        graphics.fill(path2d);
        new PathRender(ColorStroke.CURVE, Transpose.of(Tensors.of(domain, result)), false) //
            .render(geometricLayer, graphics);
      } catch (Exception exception) {
        exception.printStackTrace();
      }
    }
  }

  static void main() {
    new R1KrigingDemo().runStandalone();
  }
}
