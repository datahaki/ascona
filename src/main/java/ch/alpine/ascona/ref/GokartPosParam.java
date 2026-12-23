// code by jph
package ch.alpine.ascona.ref;

import java.util.List;

import ch.alpine.ascona.dat.GokartPos;
import ch.alpine.ascony.dat.Se2PosHz;
import ch.alpine.bridge.ref.ann.FieldSelectionCallback;
import ch.alpine.bridge.ref.ann.ReflectionMarker;

@ReflectionMarker
public final class GokartPosParam {
  @ReflectionMarker
  public static List<String> keys() {
    return GokartPos.INSTANCE.keys();
  }

  @FieldSelectionCallback("keys")
  public String string;

  public GokartPosParam() {
    String name = "tpq/20Hz/20180827T170643_5.csv";
    string = keys().contains(name) ? name : keys().getFirst();
  }

  public Se2PosHz getPosHz(int stride, int limit) {
    return GokartPos.INSTANCE.get(string, stride, limit);
  }
}
