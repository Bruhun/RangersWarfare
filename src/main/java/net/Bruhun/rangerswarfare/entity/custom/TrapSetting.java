package net.Bruhun.rangerswarfare.entity.custom;

public record TrapSetting(String key, double min, double max, double step) {

    /**
     * Rounds to the nearest multiple of {@link #step} and keeps the result between
     * {@link #min} and {@link #max}. The min and max are always allowed, even if they are
     * not multiples of the step (catapult force: 0.5, 0.6, 0.8, ... 5.0).
     */
    public double snap(double value) {
        if (value <= this.min) {
            return this.min;
        }
        if (value >= this.max) {
            return this.max;
        }
        double snapped = Math.round(value / this.step) * this.step;
        // Values are sent to clients in tenths; this also removes results like 0.6000000000000001.
        snapped = Math.round(snapped * 10.0) / 10.0;
        return Math.clamp(snapped, this.min, this.max);
    }
}
