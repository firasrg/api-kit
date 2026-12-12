package io.github.firasrg.apikit.spring.web;

/**
 * Page size policy applied to incoming requests.
 *
 * @param defaultSize page size used when the client sends none, at least 1
 * @param maxSize largest page size a client may request, at least {@code defaultSize}
 */
public record PagingPolicy(int defaultSize, int maxSize) {

  /** Default policy: 20 items per page, at most 100. */
  public static final PagingPolicy DEFAULT = new PagingPolicy(20, 100);

  public PagingPolicy {
    if (defaultSize < 1) {
      throw new IllegalArgumentException("defaultSize must be >= 1, was " + defaultSize);
    }
    if (maxSize < defaultSize) {
      throw new IllegalArgumentException(
          "maxSize must be >= defaultSize, was " + maxSize + " < " + defaultSize);
    }
  }
}
