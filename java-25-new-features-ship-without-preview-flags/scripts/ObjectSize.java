import com.sun.management.ThreadMXBean;
import java.lang.management.ManagementFactory;

record Sample(int level, int count) {}

void main() {
    int total = 1_000_000;
    var threads = (ThreadMXBean) ManagementFactory.getThreadMXBean();
    var samples = new Sample[total];

    long before = threads.getCurrentThreadAllocatedBytes();
    for (int i = 0; i < total; i++) {
        samples[i] = new Sample(i, i);
    }
    long used = threads.getCurrentThreadAllocatedBytes() - before;

    IO.println(Math.round((double) used / total) + " bytes per object");
}
