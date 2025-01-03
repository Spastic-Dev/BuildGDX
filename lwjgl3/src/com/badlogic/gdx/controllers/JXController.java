package com.badlogic.gdx.controllers;

import com.badlogic.gdx.utils.Array;
import de.ralleytn.wrapper.microsoft.xinput.XInput;
import de.ralleytn.wrapper.microsoft.xinput.XInputBatteryInformation;
import net.java.games.input.*;
import net.java.games.input.Controller;
import ru.m210projects.Build.osd.Console;
import ru.m210projects.Build.osd.OsdColor;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

import static de.ralleytn.wrapper.microsoft.xinput.XInputBatteryInformation.BATTERY_DEVTYPE_GAMEPAD;

public class JXController extends JController {

    public static final XInput XINPUT = XInput.create();
    public int playerIndex;
    private final Event tmpEvent = new Event();
    private Map<Component.Identifier, JXComponent> componentMap;

    public JXController(Controller controller) {
        super(controller);
        this.playerIndex = getUserIndex(controller);
    }

    private int getUserIndex(Controller controller) {
        try {
            Method method = controller.getClass().getDeclaredMethod("getUserIndex");
            method.setAccessible(true);
            return (int) method.invoke(controller);
        } catch (Exception ignored) {
        }
        return com.badlogic.gdx.controllers.Controller.PLAYER_IDX_UNSET;
    }

    @Override
    protected void createComponents(net.java.games.input.Controller controller) {
        Component[] components = controller.getComponents();

        buttons = new Array<>();
        axes = new Array<>();
        povs = new Array<>();
        componentMap = new HashMap<>();

        int buttonCount = 0;
        int povCount = 0;
        int axisCount = 0;

        for (Component component : components) {
            Component.Identifier componentIdentifier = component.getIdentifier();
            JXComponent c = null;
            if (componentIdentifier instanceof Component.Identifier.Button) {
                c = new JXButtonComponent(component);
                buttons.add((ButtonComponent) c);
                buttonCount++;
            } else if (componentIdentifier == Component.Identifier.Axis.POV) {
                c = new JXPovComponent(component);
                povs.add((PovComponent) c);
                povCount++;
            } else if (component.isAnalog()) {
                if (componentIdentifier == Component.Identifier.Axis.Z || componentIdentifier == Component.Identifier.Axis.RZ) {
                    c = new JXTriggerComponent(component, true);
                    buttons.add((ButtonComponent) c);
                } else {
                    c = new JXAxisComponent(component, componentIdentifier == Component.Identifier.Axis.Y || componentIdentifier == Component.Identifier.Axis.RY);
                    axes.add((AxisComponent) c);
                }
                axisCount++;
            }

            if (c != null) {
                componentMap.put(component.getIdentifier(), c);
            }
        }

        Console.out.println("Found xinput controller: \"" + getName() + "\" [buttons: " + buttonCount + " axises: " + axisCount + " povs: " + povCount + "]", OsdColor.YELLOW);
    }

    @Override
    public boolean update() {
        if (!controller.poll()) {
            return false;
        }

        EventQueue queue = controller.getEventQueue();
        while (queue.getNextEvent(tmpEvent)) {
            Component.Identifier componentIdentifier = tmpEvent.getComponent().getIdentifier();
            JXComponent component = componentMap.get(componentIdentifier);
            component.setEvent(tmpEvent);
        }

        updateButtonsState();
        updateAxisState();
        updatePovState();

        return true;
    }

    @Override
    public boolean canVibrate() {
        return controller.getRumblers().length != 0;
    }

    @Override
    public void startVibration(int duration, float strength) {
        if (canVibrate()) {
            controller.getRumblers()[0].rumble(strength);
        }
    }

    @Override
    public boolean isVibrating() {
        return false;
    }

    @Override
    public void cancelVibration() {
    }

    @Override
    public boolean supportsPlayerIndex() {
        return true;
    }

    @Override
    public int getPlayerIndex() {
        return playerIndex;
    }

    @Override
    public void setPlayerIndex(int index) {
        this.playerIndex = index;
    }

    @Override
    public ControllerPowerLevel getPowerLevel() {
        if (XINPUT != null && playerIndex != com.badlogic.gdx.controllers.Controller.PLAYER_IDX_UNSET) {
            XInputBatteryInformation information = new XInputBatteryInformation();
            int out = XINPUT.XInputGetBatteryInformation(playerIndex, BATTERY_DEVTYPE_GAMEPAD, information);
            if (out == 0) {
                if (information.batteryType == XInputBatteryInformation.BatteryType.WIRED) {
                    return ControllerPowerLevel.POWER_WIRED;
                } else {
                    switch (information.batteryLevel) {
                        case EMPTY:
                            return ControllerPowerLevel.POWER_EMPTY;
                        case LOW:
                            return ControllerPowerLevel.POWER_LOW;
                        case MEDIUM:
                            return ControllerPowerLevel.POWER_MEDIUM;
                        case FULL:
                            return ControllerPowerLevel.POWER_FULL;
                    }
                }
            }
        }
        return ControllerPowerLevel.POWER_UNKNOWN;
    }

    private interface JXComponent extends JComponent {
        void setEvent(Event event);
    }

    protected static class JXButtonComponent extends ButtonComponent implements JXComponent {
        private final Event event = new Event();

        public JXButtonComponent(Component component) {
            super(component);
        }

        @Override
        public void setEvent(Event event) {
            this.event.set(event);
        }

        @Override
        public float getValue() {
            return event.getValue();
        }
    }

    protected static class JXPovComponent extends PovComponent implements JXComponent {

        private final Event event = new Event();

        public JXPovComponent(Component component) {
            super(component);
        }

        @Override
        public void setEvent(Event event) {
            this.event.set(event);
        }

        @Override
        public float getValue() {
            return event.getValue();
        }
    }

    protected static class JXTriggerComponent extends TriggerComponent implements JXComponent {
        private final Event event = new Event();

        public JXTriggerComponent(Component component, boolean direction) {
            super(component, direction);
        }

        @Override
        public void setEvent(Event event) {
            this.event.set(event);
        }

        @Override
        public float getValue() {
            return event.getValue();
        }
    }

    protected static class JXAxisComponent extends AxisComponent implements JXComponent {
        private final Event event = new Event();
        private final boolean invert;

        public JXAxisComponent(Component component, boolean invert) {
            super(component);
            this.invert = invert;
        }

        @Override
        public void setEvent(Event event) {
            this.event.set(event);
        }

        @Override
        public float getValue() {
            return invert ? -event.getValue() : event.getValue();
        }
    }
}
