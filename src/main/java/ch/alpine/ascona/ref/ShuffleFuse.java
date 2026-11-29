// code by jph
package ch.alpine.ascona.ref;

import ch.alpine.bridge.ref.Fuse;
import ch.alpine.bridge.ref.ann.ReflectionMarker;

@ReflectionMarker
public class ShuffleFuse {
  public transient Fuse shuffle = Fuse.init();
}
