// code by jph
package ch.alpine.ascona.ref;

import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.bridge.util.Fuse;

@ReflectionMarker
public class ShuffleFuse {
  public transient Fuse shuffle = Fuse.init();
}
