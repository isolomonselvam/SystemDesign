package com.designpatterns.structural.bridge;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the Bridge pattern implementation.
 * The point of the bridge is that any remote works with any device, so the tests pair them up.
 */
class BridgeTest {

    private TV tv;
    private Radio radio;

    @BeforeEach
    void setUp() {
        tv = new TV();
        radio = new Radio();
    }

    @Test
    @DisplayName("Should turn a device on and off through the abstraction")
    void testPowerThroughRemote() {
        BasicRemote remote = new BasicRemote(tv);

        assertFalse(tv.isEnabled());
        remote.turnOn();
        assertTrue(tv.isEnabled());
        remote.turnOff();
        assertFalse(tv.isEnabled());
    }

    @Test
    @DisplayName("Should toggle power through the abstraction")
    void testTogglePower() {
        BasicRemote remote = new BasicRemote(radio);

        remote.togglePower();
        assertTrue(radio.isEnabled());
        remote.togglePower();
        assertFalse(radio.isEnabled());
    }

    @Test
    @DisplayName("Should change volume by 10 in each direction")
    void testVolumeSteps() {
        BasicRemote remote = new BasicRemote(tv);
        remote.setVolume(40);

        remote.volumeUp();
        assertEquals(50, tv.getVolume());
        remote.volumeDown();
        assertEquals(40, tv.getVolume());
    }

    @Test
    @DisplayName("Should clamp volume to the 0-100 range")
    void testVolumeClamping() {
        BasicRemote remote = new BasicRemote(tv);

        remote.setVolume(150);
        assertEquals(100, tv.getVolume());
        remote.setVolume(-20);
        assertEquals(0, tv.getVolume());
    }

    @Test
    @DisplayName("Should drive two different devices with the same remote type")
    void testSameRemoteDifferentDevices() {
        BasicRemote tvRemote = new BasicRemote(tv);
        BasicRemote radioRemote = new BasicRemote(radio);

        tvRemote.turnOn();
        tvRemote.setVolume(70);
        radioRemote.turnOn();
        radioRemote.setVolume(30);

        assertTrue(tv.isEnabled());
        assertTrue(radio.isEnabled());
        assertEquals(70, tv.getVolume());
        assertEquals(30, radio.getVolume());
    }

    @Test
    @DisplayName("Should drive the same device with two different remote types")
    void testSameDeviceDifferentRemotes() {
        BasicRemote basic = new BasicRemote(tv);
        AdvancedRemote advanced = new AdvancedRemote(tv);

        basic.turnOn();
        basic.setVolume(60);
        advanced.setVolumeWithPercentage(25);

        assertEquals(25, tv.getVolume());
        assertTrue(tv.isEnabled());
    }

    @Test
    @DisplayName("Should mute and restore the previous volume")
    void testMuteRestoresVolume() {
        AdvancedRemote remote = new AdvancedRemote(tv);
        remote.turnOn();
        remote.setVolume(65);

        remote.mute();
        assertEquals(0, tv.getVolume());

        remote.mute();
        assertEquals(65, tv.getVolume(), "Unmute must restore the volume from before the mute");
    }

    @Test
    @DisplayName("Should power on and set a comfortable volume in quick setup")
    void testQuickSetup() {
        AdvancedRemote remote = new AdvancedRemote(radio);
        radio.setVolume(5);

        remote.quickSetup();

        assertTrue(radio.isEnabled());
        assertEquals(50, radio.getVolume());
    }

    @Test
    @DisplayName("Should keep the mute state consistent with quick setup")
    void testQuickSetupClearsMute() {
        AdvancedRemote remote = new AdvancedRemote(tv);
        remote.turnOn();
        remote.setVolume(80);
        remote.mute();
        assertEquals(0, tv.getVolume());

        remote.quickSetup();

        assertEquals(50, tv.getVolume(), "Quick setup should leave the device audible");
    }

    @Test
    @DisplayName("Should change a TV channel only while the TV is on")
    void testTvChannel() {
        tv.setChannel(5);
        assertEquals(1, tv.getChannel(), "An off TV should ignore a channel change");

        tv.powerOn();
        tv.setChannel(5);
        assertEquals(5, tv.getChannel());
    }

    @Test
    @DisplayName("Should tune a radio only while it is on and inside the FM band")
    void testRadioFrequency() {
        radio.setFrequency(95.5);
        assertEquals(101.5, radio.getFrequency(), "An off radio should ignore tuning");

        radio.powerOn();
        radio.setFrequency(95.5);
        assertEquals(95.5, radio.getFrequency());

        radio.setFrequency(200.0);
        assertEquals(95.5, radio.getFrequency(), "Out-of-band frequencies are refused");
    }

    @Test
    @DisplayName("Should report volume through the abstraction, not the device")
    void testVolumeReadThroughAbstraction() {
        AdvancedRemote remote = new AdvancedRemote(tv);
        remote.setVolume(45);

        assertEquals(45, remote.getVolume());
        assertEquals(tv.getVolume(), remote.getVolume());
    }
}
