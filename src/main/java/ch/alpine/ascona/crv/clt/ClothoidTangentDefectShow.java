// code by jph
package ch.alpine.ascona.crv.clt;

import java.util.LinkedList;
import java.util.List;

import ch.alpine.bridge.fig.Show;
import ch.alpine.bridge.fig.plt.ListPlot;
import ch.alpine.bridge.fig.plt.ReImPlot;
import ch.alpine.bridge.fig.plt.StringPlot;
import ch.alpine.bridge.fig.plt.StringPlot.StringItem;
import ch.alpine.sophus.clt.ClothoidContext;
import ch.alpine.sophus.clt.ClothoidSolutions;
import ch.alpine.sophus.clt.ClothoidTangentDefect;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.TensorMap;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.io.DecimalForm;
import ch.alpine.tensor.sca.Clip;

record ClothoidTangentDefectShow(Scalar s1, Scalar s2, Clip clip) {
  public static ClothoidTangentDefectShow of(ClothoidContext clothoidContext, Clip clip) {
    return new ClothoidTangentDefectShow(clothoidContext.s1(), clothoidContext.s2(), clip);
  }

  public Show getShow() {
    ClothoidTangentDefect clothoidTangentDefect = ClothoidTangentDefect.of(s1, s2);
    ClothoidSolutions clothoidSolutions = new ClothoidSolutions(clothoidTangentDefect, clip);
    Show show = new Show("Clothoid Tangent Defect");
    show.add(ReImPlot.of(clothoidTangentDefect, clip));
    Tensor zeros = TensorMap.of(l -> Tensors.of(l, l.maps(Scalar::zero)), clothoidSolutions.lambdas());
    show.add(ListPlot.of(zeros));
    List<StringItem> list = new LinkedList<>();
    for (Tensor _l : clothoidSolutions.lambdas()) {
      Scalar l = (Scalar) _l;
      list.add(StringItem.of(Tensor.wrap(l, l.zero()), "" + l.maps(DecimalForm._4)));
    }
    show.add(StringPlot.of(list));
    return show;
  }
}
