/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */
package com.hanafi.monitor.javamonitorsource;

import oshi.SystemInfo;
import oshi.hardware.CentralProcessor;
import oshi.hardware.GlobalMemory;
import oshi.hardware.VirtualMemory;
import oshi.hardware.HWDiskStore;
import oshi.hardware.HardwareAbstractionLayer;

public class JavaMonitorSource {

    public static void main(String[] args) throws Exception {

        SystemInfo si = new SystemInfo();
        HardwareAbstractionLayer hal = si.getHardware();

        GlobalMemory memory = hal.getMemory();
        CentralProcessor cpu = hal.getProcessor();
        VirtualMemory vmem = memory.getVirtualMemory();

        long[] oldTicks = cpu.getSystemCpuLoadTicks();
        long oldWrite = getDiskWrite(hal);

        long lastTime = System.nanoTime();

        System.out.println("=== SYSTEM MONITOR ===");

        while (!Thread.currentThread().isInterrupted()) {

            long currentTime = System.nanoTime();
            double seconds = (currentTime - lastTime) / 1_000_000_000.0;
            lastTime = currentTime;

            // ===== RAM =====
            long totalRam = memory.getTotal();
            long availableRam = memory.getAvailable();
            long usedRam = totalRam - availableRam;

            double usedGB = usedRam / 1024.0 / 1024.0 / 1024.0;
            double totalGB = totalRam / 1024.0 / 1024.0 / 1024.0;

            // ===== SWAP =====
            double swapTotalGB = vmem.getSwapTotal() / 1024.0 / 1024.0 / 1024.0;
            double swapUsedGB = vmem.getSwapUsed() / 1024.0 / 1024.0 / 1024.0;

            // ===== CPU =====
            double cpuLoad = cpu.getSystemCpuLoadBetweenTicks(oldTicks) * 100;
            oldTicks = cpu.getSystemCpuLoadTicks();

            // ===== DISK =====
            long newWrite = getDiskWrite(hal);
            double writeMBps = (newWrite - oldWrite) / 1024.0 / 1024.0 / seconds;
            oldWrite = newWrite;

            // ===== OUTPUT (1x print lebih efisien) =====
            System.out.printf(
                    "CPU: %6.2f%% | RAM: %5.2f/%5.2f GB | SWAP: %4.2f/%4.2f GB | DISK W: %6.2f MB/s%n",
                    cpuLoad, usedGB, totalGB, swapUsedGB, swapTotalGB, writeMBps
            );

            Thread.sleep(3000);
        }
    }

    private static long getDiskWrite(HardwareAbstractionLayer hal) {

        long total = 0;

        for (HWDiskStore disk : hal.getDiskStores()) {
            disk.updateAttributes();
            total += disk.getWriteBytes();
        }

        return total;
    }
}
