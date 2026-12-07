// code by jph
package ch.alpine.ascona.euclid.mpm;

import ch.alpine.bridge.fig.Show;
import ch.alpine.bridge.fig.ShowManipulate;
import ch.alpine.bridge.fig.plt.ListPlot;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.bridge.util.Fuse;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;

@ReflectionMarker
class MpmDemo extends ShowManipulate {
  public transient Fuse fuse = new Fuse(true);
  final MPM2D mpm2d = new MPM2D();

  @Override
  protected Show getShow() {
    mpm2d.simulate();
    Tensor points = Tensor.of(mpm2d.particles.stream().map(p -> Tensors.vector(p.x, p.y)));
    Show show = new Show();
    show.add(ListPlot.of(points));
    return show;
  }

  static void main() {
    new MpmDemo().runStandalone();
  }
}
