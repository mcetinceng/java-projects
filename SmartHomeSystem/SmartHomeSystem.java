import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Scanner;

/**
 * SmartHomeSystem is the brain of the system.
 * It has several methods, and it controls them in the main method with switch-case.
 * Also, it controls the time, and it formats the given time input to wanted format.
 */
public class SmartHomeSystem {
    private ArrayList<SmartDevice> allDevices;
    private LocalDateTime currentTime;
    private DateTimeFormatter formatter;

    public SmartHomeSystem() {
        this.allDevices = new ArrayList<>();
        this.formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH:mm:ss");
    }

    public static void main(String[] args) {
        if (args.length < 2) {
            System.out.println("Usage: java SmartHomeSystem <inputFile> <outputFile>");
            return;
        }
        try {
            SmartHomeSystem manager = new SmartHomeSystem();

            String inputFile = args[0];
            String outputFile = args[1];
            File file = new File(inputFile);
            Scanner scan = new Scanner(file);
            PrintWriter fileWriter = new PrintWriter(outputFile);

            boolean isInitialTimeSet = true;
            String lastCommand = "";
            while (scan.hasNextLine()){
                String line = scan.nextLine();
                if (line.trim().isEmpty()){
                    continue;
                }

                fileWriter.println("COMMAND: " + line);

                String[] parts = line.split("\t");
                String command = parts[0];
                lastCommand = command;
                if (isInitialTimeSet){
                    if (!command.equals("SetInitialTime") || parts.length < 2){
                        fileWriter.println("ERROR: First command must be set initial time! Program is going to terminate!");
                        break;
                    } else {
                        boolean isSuccess = manager.setInitialTime(parts[1], fileWriter);
                        if (isSuccess) {
                            isInitialTimeSet = false;
                        } else {
                            break;
                        }
                    }
                }
                else {
                    switch (command){
                        case "Add":
                            manager.addDevice(parts, fileWriter);
                            break;
                        case "Remove":
                            manager.removeDevice(parts, fileWriter);
                            break;
                        case "Switch":
                            manager.switchDevice(parts, fileWriter);
                            break;
                        case "ChangeName":
                            manager.changeName(parts, fileWriter);
                            break;
                        case "PlugIn":
                            manager.plugIn(parts, fileWriter);
                            break;
                        case "PlugOut":
                            manager.plugOut(parts, fileWriter);
                            break;
                        case "SetTime":
                            manager.setTime(parts, fileWriter);
                            break;
                        case "SkipMinutes":
                            manager.skipMinutes(parts, fileWriter);
                            break;
                        case "SetKelvin":
                            manager.setKelvin(parts, fileWriter);
                            break;
                        case "SetBrightness":
                            manager.setBrightness(parts, fileWriter);
                            break;
                        case "SetColorCode":
                            manager.setColorCode(parts, fileWriter);
                            break;
                        case "SetWhite":
                            manager.setWhite(parts, fileWriter);
                            break;
                        case "SetColor":
                            manager.setColor(parts, fileWriter);
                            break;
                        case "SetSwitchTime":
                            manager.setSwitchTime(parts, fileWriter);
                            break;
                        case "ZReport":
                            manager.printZReport(parts, fileWriter);
                            break;
                        case "Nop":
                            manager.nop(parts, fileWriter);
                            break;
                        default:
                            fileWriter.println("ERROR: Erroneous command!");
                            break;
                    }
                }
            }
            String[] lastArray = new String[1];
            lastArray[0] = "ZReport";
            if (!isInitialTimeSet && !lastCommand.equals("ZReport")){
                fileWriter.println("ZReport:");
                manager.printZReport(lastArray, fileWriter);
            }
            scan.close();
            fileWriter.close();

        } catch (FileNotFoundException e) {
            System.out.println("File not found: " + e.getMessage());
        }
    }

    public boolean setInitialTime(String timeStr, PrintWriter fileWriter) {
        try {
            currentTime = LocalDateTime.parse(timeStr, formatter);
            fileWriter.println("SUCCESS: Time has been set to " + timeStr + "!");
            return true;
        } catch (DateTimeParseException e) {
            fileWriter.println("ERROR: Format of the initial date is wrong! Program is going to terminate!");
            return false;
        }
    }

    /**
     * This method adds the given device to smart home system.
     * deviceType variable is String, with the help of switch-case it finds the desired type of device and according to length of input -line- it sends to correct constructor of that device.
     * @param parts is the command line from input, such as "Add	SmartPlug	Plug1"
     * @param fileWriter is the PrintWriter object that prints output to the wanted output file.
     */
    public void addDevice(String[] parts, PrintWriter fileWriter) {
        if (parts.length < 3) {
            fileWriter.println("ERROR: Erroneous command!");
            return;
        }
        String deviceType = parts[1];
        String name = parts[2];
        boolean nameExists = false;
        for (SmartDevice device : allDevices) {
            if (device.getDeviceName().equals(name)) {
                nameExists = true;
                break;
            }
        }

        try {
            switch (deviceType) {
                case "SmartPlug":
                    if (parts.length == 3) {
                        if (nameExists) {
                            fileWriter.println("ERROR: There is already a smart device with same name!");
                            return;
                        }
                        allDevices.add(new SmartPlug(name));
                    } else if (parts.length == 4) {
                        String status = parts[3];
                        if (status.equals("On") || status.equals("Off")) {
                            if (nameExists) {
                                fileWriter.println("ERROR: There is already a smart device with same name!");
                                return;
                            }
                            SmartPlug newPlug = new SmartPlug(name);
                            newPlug.setSwitchedOn(status.equals("On"));
                            allDevices.add(newPlug);
                        } else {
                            fileWriter.println("ERROR: Erroneous command!");
                        }
                    } else if (parts.length == 5) {
                        String status = parts[3];
                        double ampere = Double.parseDouble(parts[4]);

                        if (status.equals("On") || status.equals("Off")) {
                            if (nameExists) {
                                fileWriter.println("ERROR: There is already a smart device with same name!");
                                return;
                            }
                            SmartPlug newPlug = new SmartPlug(name);
                            newPlug.setSwitchedOn(status.equals("On"));
                            newPlug.setAmpere(ampere);
                            newPlug.setPlugIn(true);
                            allDevices.add(newPlug);
                        } else {
                            fileWriter.println("ERROR: Erroneous command!");
                        }
                    } else {
                        fileWriter.println("ERROR: Erroneous command!");
                    }
                    break;

                case "SmartLamp":
                    if (parts.length == 3) {
                        if (nameExists) {
                            fileWriter.println("ERROR: There is already a smart device with same name!");
                            return;
                        }
                        allDevices.add(new SmartLamp(name));
                    } else if (parts.length == 4) {
                        String status = parts[3];
                        if (status.equals("On") || status.equals("Off")) {
                            if (nameExists) {
                                fileWriter.println("ERROR: There is already a smart device with same name!");
                                return;
                            }
                            SmartLamp newLamp = new SmartLamp(name);
                            newLamp.setSwitchedOn(status.equals("On"));
                            allDevices.add(newLamp);
                        } else {
                            fileWriter.println("ERROR: Erroneous command!");
                        }
                    } else if (parts.length == 6) {
                        String status = parts[3];
                        int kelvinValue = Integer.parseInt(parts[4]);
                        int brightValue = Integer.parseInt(parts[5]);
                        if (status.equals("On") || status.equals("Off")) {
                            if (nameExists) {
                                fileWriter.println("ERROR: There is already a smart device with same name!");
                                return;
                            }
                            SmartLamp newLamp = new SmartLamp(name, status.equals("On"), kelvinValue, brightValue);
                            allDevices.add(newLamp);
                        } else {
                            fileWriter.println("ERROR: Erroneous command!");
                        }
                    } else {
                        fileWriter.println("ERROR: Erroneous command!");
                    }
                    break;

                case "SmartCamera":
                    if (parts.length == 4) {
                        if (nameExists) {
                            fileWriter.println("ERROR: There is already a smart device with same name!");
                            return;
                        }
                        double MBPerMin = Double.parseDouble(parts[3]);
                        allDevices.add(new SmartCamera(name, MBPerMin));
                    } else if (parts.length == 5) {
                        double MBPerMin = Double.parseDouble(parts[3]);
                        String status = parts[4];
                        if (status.equals("On") || status.equals("Off")) {
                            if (nameExists) {
                                fileWriter.println("ERROR: There is already a smart device with same name!");
                                return;
                            }
                            SmartCamera newCamera = new SmartCamera(name, MBPerMin, status.equals("On"));
                            allDevices.add(newCamera);
                        } else {
                            fileWriter.println("ERROR: Erroneous command!");
                        }
                    } else {
                        fileWriter.println("ERROR: Erroneous command!");
                    }
                    break;
                case "SmartColorLamp":
                    if (parts.length == 3) {
                        if (nameExists) {
                            fileWriter.println("ERROR: There is already a smart device with same name!");
                            return;
                        }
                        allDevices.add(new SmartColorLamp(name));
                    } else if (parts.length == 4) {
                        String status = parts[3];
                        if (status.equals("On") || status.equals("Off")) {
                            if (nameExists) {
                                fileWriter.println("ERROR: There is already a smart device with same name!");
                                return;
                            }
                            SmartColorLamp newSmartColorLamp = new SmartColorLamp(name, status.equals("On"));
                            allDevices.add(newSmartColorLamp);
                        } else {
                            fileWriter.println("ERROR: Erroneous command!");
                        }
                    } else if (parts.length == 6) {
                        String status = parts[3];
                        String valueStr = parts[4];
                        int brightValue = Integer.parseInt(parts[5]);
                        if (status.equals("On") || status.equals("Off")) {
                            if (valueStr.startsWith("0x") || valueStr.startsWith("0X")){
                                if (nameExists) {
                                    fileWriter.println("ERROR: There is already a smart device with same name!");
                                    return;
                                }
                                Integer colorValue = Integer.decode(valueStr);
                                SmartColorLamp newSmartColorLamp = new SmartColorLamp(name, status.equals("On"), colorValue, brightValue);
                                allDevices.add(newSmartColorLamp);
                            }
                            else {
                                if (nameExists) {
                                    fileWriter.println("ERROR: There is already a smart device with same name!");
                                    return;
                                }
                                int kelvinValue = Integer.parseInt(valueStr);
                                SmartColorLamp newSmartColorLamp = new SmartColorLamp(name, status.equals("On"), kelvinValue, brightValue);
                                allDevices.add(newSmartColorLamp);
                            }
                        } else {
                            fileWriter.println("ERROR: Erroneous command!");
                        }
                    } else {
                        fileWriter.println("ERROR: Erroneous command!");
                    }
                    break;

                default:
                    fileWriter.println("ERROR: Erroneous command!");
                    break;
            }

        } catch (Exception e) {
            if (e.getMessage() != null && e.getMessage().contains("ERROR:")) {
                fileWriter.println(e.getMessage());
            } else {
                fileWriter.println("ERROR: Erroneous command!");
            }
        }
        if (!allDevices.isEmpty()) {
            SmartDevice justAdded = allDevices.get(allDevices.size() - 1);
            if (justAdded instanceof SmartCamera) {
                ((SmartCamera) justAdded).setLastOperationTime(currentTime);
            } else if (justAdded instanceof SmartPlug) {
                ((SmartPlug) justAdded).setLastOperationTime(currentTime);
            }
        }
    }
    public void removeDevice(String[] parts, PrintWriter fileWriter) {
        if (parts.length != 2) {
            fileWriter.println("ERROR: Erroneous command!");
            return;
        }
        String removeName = parts[1];
        SmartDevice deviceToRemove = null;
        for (SmartDevice device : allDevices) {
            if (device.getDeviceName().equals(removeName)) {
                deviceToRemove = device;
                break;
            }
        }
        if (deviceToRemove == null) {
            fileWriter.println("ERROR: There is not such a device!");
        } else {
            if (deviceToRemove instanceof SmartPlug){
                ((SmartPlug) deviceToRemove).updateEnergy(currentTime);
            } else if (deviceToRemove instanceof SmartCamera) {
                ((SmartCamera) deviceToRemove).updateStorage(currentTime);
            }
            deviceToRemove.setSwitchedOn(false);
            fileWriter.println("SUCCESS: Information about removed smart device is as follows:");
            fileWriter.println(deviceToRemove.zReport());
            allDevices.remove(deviceToRemove);
        }
    }
    public void switchDevice(String[] parts, PrintWriter fileWriter) {
        if (parts.length != 3) {
            fileWriter.println("ERROR: Erroneous command!");
            return;
        }

        String name = parts[1];
        String status = parts[2];

        if (!status.equals("On") && !status.equals("Off")) {
            fileWriter.println("ERROR: Erroneous command!");
            return;
        }

        SmartDevice targetDevice = null;
        for (SmartDevice device : allDevices) {
            if (device.getDeviceName().equals(name)) {
                targetDevice = device;
                break;
            }
        }

        if (targetDevice == null) {
            fileWriter.println("ERROR: There is not such a device!");
            return;
        }

        boolean isCommandOn = status.equals("On");

        if (targetDevice.isSwitchedOn() == isCommandOn) {
            if (isCommandOn) {
                fileWriter.println("ERROR: This device is already switched on!");
            } else {
                fileWriter.println("ERROR: This device is already switched off!");
            }
            return;
        }
        if (targetDevice instanceof SmartCamera) {
            ((SmartCamera) targetDevice).updateStorage(currentTime);
        }
        else if (targetDevice instanceof SmartPlug) {
            ((SmartPlug) targetDevice).updateEnergy(currentTime);
        }

        targetDevice.setSwitchedOn(isCommandOn);
    }

    public void changeName(String[] parts, PrintWriter fileWriter) {
        if (parts.length != 3) {
            fileWriter.println("ERROR: Erroneous command!");
            return;
        }

        String oldName = parts[1];
        String newName = parts[2];

        if (oldName.equals(newName)) {
            fileWriter.println("ERROR: Both of the names are the same, nothing changed!");
            return;
        }

        SmartDevice targetDevice = null;
        boolean newNameExists = false;

        for (SmartDevice device : allDevices) {
            if (device.getDeviceName().equals(oldName)) {
                targetDevice = device;
            }
            if (device.getDeviceName().equals(newName)) {
                newNameExists = true;
            }
        }

        if (targetDevice == null) {
            fileWriter.println("ERROR: There is not such a device!");
            return;
        }

        if (newNameExists) {
            fileWriter.println("ERROR: There is already a smart device with same name!");
            return;
        }

        targetDevice.setDeviceName(newName);
    }

    public void plugIn(String[] parts, PrintWriter fileWriter) {
        if (parts.length != 3) {
            fileWriter.println("ERROR: Erroneous command!");
            return;
        }

        String name = parts[1];
        SmartDevice targetDevice = null;

        for (SmartDevice device : allDevices) {
            if (device.getDeviceName().equals(name)) {
                targetDevice = device;
                break;
            }
        }

        if (targetDevice == null || !(targetDevice instanceof SmartPlug)) {
            fileWriter.println("ERROR: This device is not a smart plug!");
            return;
        }

        SmartPlug plug = (SmartPlug) targetDevice;

        if (plug.isPlugIn()) {
            fileWriter.println("ERROR: There is already an item plugged in to that plug!");
            return;
        }

        try {
            double ampere = Double.parseDouble(parts[2]);
            plug.setAmpere(ampere);

            plug.updateEnergy(currentTime);

            plug.setPlugIn(true);
        } catch (Exception e) {
            if (e.getMessage() != null && e.getMessage().contains("ERROR:")) {
                fileWriter.println(e.getMessage());
            } else {
                fileWriter.println("ERROR: Erroneous command!");
            }
        }
    }

    public void plugOut(String[] parts, PrintWriter fileWriter) {
        if (parts.length != 2) {
            fileWriter.println("ERROR: Erroneous command!");
            return;
        }

        String name = parts[1];
        SmartDevice targetDevice = null;

        for (SmartDevice device : allDevices) {
            if (device.getDeviceName().equals(name)) {
                targetDevice = device;
                break;
            }
        }

        if (targetDevice == null || !(targetDevice instanceof SmartPlug)) {
            fileWriter.println("ERROR: This device is not a smart plug!");
            return;
        }

        SmartPlug plug = (SmartPlug) targetDevice;

        if (!plug.isPlugIn()) {
            fileWriter.println("ERROR: This plug has no item to plug out from that plug!");
            return;
        }

        plug.updateEnergy(currentTime);

        plug.setPlugIn(false);
    }

    public void setTime(String[] parts, PrintWriter fileWriter) {
        if (parts.length != 2) {
            fileWriter.println("ERROR: Erroneous command!");
            return;
        }

        try {
            LocalDateTime targetTime = LocalDateTime.parse(parts[1], formatter);

            if (targetTime.isBefore(currentTime)) {
                fileWriter.println("ERROR: Time cannot be reversed!");
                return;
            }

            if (targetTime.equals(currentTime)) {
                fileWriter.println("ERROR: There is nothing to change!");
                return;
            }

            processTimeSkip(targetTime);

        } catch (DateTimeParseException e) {
            fileWriter.println("ERROR: Time format is not correct!");
        }
    }

    public void skipMinutes(String[] parts, PrintWriter fileWriter) {
        if (parts.length != 2) {
            fileWriter.println("ERROR: Erroneous command!");
            return;
        }

        try {
            int minutesToSkip = Integer.parseInt(parts[1]);

            if (minutesToSkip < 0) {
                fileWriter.println("ERROR: Time cannot be reversed!");
                return;
            } else if (minutesToSkip == 0) {
                fileWriter.println("ERROR: There is nothing to skip!");
                return;
            }

            LocalDateTime targetTime = currentTime.plusMinutes(minutesToSkip);
            processTimeSkip(targetTime);

        } catch (NumberFormatException e) {
            fileWriter.println("ERROR: Erroneous command!");
        }
    }
    public void setKelvin(String[] parts, PrintWriter fileWriter) {
        if (parts.length != 3) { fileWriter.println("ERROR: Erroneous command!"); return; }
        SmartDevice target = null;
        for (SmartDevice device : allDevices) {
            if (device.getDeviceName().equals(parts[1])) { target = device; break; }
        }
        if (target == null || !(target instanceof SmartLamp)) {
            fileWriter.println("ERROR: This device is not a smart lamp!"); return;
        }
        try {
            int kelvin = Integer.parseInt(parts[2]);
            ((SmartLamp) target).setKelvin(kelvin);
        } catch (Exception e) {
            if (e.getMessage() != null && e.getMessage().contains("ERROR:")) fileWriter.println(e.getMessage());
            else fileWriter.println("ERROR: Erroneous command!");
        }
    }

    public void setBrightness(String[] parts, PrintWriter fileWriter) {
        if (parts.length != 3) { fileWriter.println("ERROR: Erroneous command!"); return; }
        SmartDevice target = null;
        for (SmartDevice device : allDevices) {
            if (device.getDeviceName().equals(parts[1])) { target = device; break; }
        }
        if (target == null || !(target instanceof SmartLamp)) {
            fileWriter.println("ERROR: This device is not a smart lamp!"); return;
        }
        try {
            int brightness = Integer.parseInt(parts[2]);
            ((SmartLamp) target).setBrightness(brightness);
        } catch (Exception e) {
            if (e.getMessage() != null && e.getMessage().contains("ERROR:")) fileWriter.println(e.getMessage());
            else fileWriter.println("ERROR: Erroneous command!");
        }
    }

    public void setColorCode(String[] parts, PrintWriter fileWriter) {
        if (parts.length != 3) { fileWriter.println("ERROR: Erroneous command!"); return; }
        SmartDevice target = null;
        for (SmartDevice device : allDevices) {
            if (device.getDeviceName().equals(parts[1])) { target = device; break; }
        }
        if (target == null || !(target instanceof SmartColorLamp)) {
            fileWriter.println("ERROR: This device is not a smart color lamp!"); return;
        }
        try {
            String valueStr = parts[2];
            if (valueStr.startsWith("0x") || valueStr.startsWith("0X")) {
                int colorCode = Integer.decode(valueStr);
                ((SmartColorLamp) target).setColorCode(colorCode);
            } else {
                fileWriter.println("ERROR: Erroneous command!");
            }
        } catch (Exception e) {
            if (e.getMessage() != null && e.getMessage().contains("ERROR:")) fileWriter.println(e.getMessage());
            else fileWriter.println("ERROR: Erroneous command!");
        }
    }

    public void setWhite(String[] parts, PrintWriter fileWriter) {
        if (parts.length != 4) { fileWriter.println("ERROR: Erroneous command!"); return; }
        SmartDevice target = null;
        for (SmartDevice device : allDevices) {
            if (device.getDeviceName().equals(parts[1])) { target = device; break; }
        }
        if (target == null || !(target instanceof SmartLamp)) {
            fileWriter.println("ERROR: This device is not a smart lamp!"); return;
        }
        try {
            int kelvin = Integer.parseInt(parts[2]);
            int brightness = Integer.parseInt(parts[3]);
            if (kelvin < 2000 || kelvin > 6500){
                throw new NotInTheRange("ERROR: Kelvin value must be in range of 2000K-6500K!");
            }
            if (brightness < 0 || brightness > 100){
                throw new NotInTheRange("ERROR: Brightness must be in range of 0%-100%!");
            }
            ((SmartLamp) target).setKelvin(kelvin);
            ((SmartLamp) target).setBrightness(brightness);
        } catch (Exception e) {
            if (e.getMessage() != null && e.getMessage().contains("ERROR:")) fileWriter.println(e.getMessage());
            else fileWriter.println("ERROR: Erroneous command!");
        }
    }

    public void setColor(String[] parts, PrintWriter fileWriter) {
        if (parts.length != 4) { fileWriter.println("ERROR: Erroneous command!"); return; }
        SmartDevice target = null;
        for (SmartDevice device : allDevices) {
            if (device.getDeviceName().equals(parts[1])) { target = device; break; }
        }
        if (target == null || !(target instanceof SmartColorLamp)) {
            fileWriter.println("ERROR: This device is not a smart color lamp!"); return;
        }
        try {
            String valueStr = parts[2];
            int brightness = Integer.parseInt(parts[3]);
            if (valueStr.startsWith("0x") || valueStr.startsWith("0X")) {
                int colorCode = Integer.decode(valueStr);
                if (colorCode < 0x000000 || colorCode > 0xFFFFFF){
                    throw new NotInTheRange("ERROR: Color code value must be in range of 0x0-0xFFFFFF!");
                }
                if (brightness < 0 || brightness > 100){
                    throw new NotInTheRange("ERROR: Brightness must be in range of 0%-100%!");
                }
                ((SmartColorLamp) target).setColorCode(colorCode);
                ((SmartColorLamp) target).setBrightness(brightness);
            } else {
                fileWriter.println("ERROR: Erroneous command!");
            }
        } catch (Exception e) {
            if (e.getMessage() != null && e.getMessage().contains("ERROR:")) fileWriter.println(e.getMessage());
            else fileWriter.println("ERROR: Erroneous command!");
        }
    }

    public void setSwitchTime(String[] parts, PrintWriter fileWriter) {
        if (parts.length != 3) {
            fileWriter.println("ERROR: Erroneous command!");
            return;
        }

        String name = parts[1];
        SmartDevice targetDevice = null;

        for (SmartDevice device : allDevices) {
            if (device.getDeviceName().equals(name)) {
                targetDevice = device;
                break;
            }
        }

        if (targetDevice == null) {
            fileWriter.println("ERROR: There is not such a device!");
            return;
        }

        try {
            LocalDateTime targetTime = LocalDateTime.parse(parts[2], formatter);

            if (targetTime.isBefore(currentTime)) {
                fileWriter.println("ERROR: Switch time cannot be in the past!");
                return;
            }

            targetDevice.setSwitchTime(targetTime);
            Collections.sort(allDevices);
            processTimeSkip(currentTime);

        } catch (DateTimeParseException e) {
            fileWriter.println("ERROR: Time format is not correct!");
        }
    }

    public void printZReport(String[] parts, PrintWriter fileWriter) {
        if (parts.length != 1) {
            fileWriter.println("ERROR: Erroneous command!");
            return;
        }

        Collections.sort(allDevices);

        fileWriter.println("Time is:\t" + currentTime.format(formatter));
        for (SmartDevice device : allDevices) {
            fileWriter.println(device.zReport());
        }
    }

    /**
     * Moves the system time to the target by stopping at each scheduled event.
     * It updates storage and energy usage at every stop to ensure no events are skipped.
     * @param targetTime the final LocalDateTime that the system is trying to reach.
     */
    private void processTimeSkip(LocalDateTime targetTime) {
        while (true) {
            LocalDateTime earliestTime = null;

            for (SmartDevice device : allDevices) {
                if (device.getSwitchTime() != null && !device.getSwitchTime().isAfter(targetTime)) {
                    if (earliestTime == null || device.getSwitchTime().isBefore(earliestTime)) {
                        earliestTime = device.getSwitchTime();
                    }
                }
            }

            if (earliestTime == null) {
                break;
            }

            currentTime = earliestTime;

            for (SmartDevice device : allDevices) {
                if (device.getSwitchTime() != null && device.getSwitchTime().equals(earliestTime)) {
                    if (device instanceof SmartCamera) {
                        ((SmartCamera) device).updateStorage(currentTime);
                    } else if (device instanceof SmartPlug) {
                        ((SmartPlug) device).updateEnergy(currentTime);
                    }
                    device.setSwitchedOn(!device.isSwitchedOn());
                }
            }

            Collections.sort(allDevices);
        }

        currentTime = targetTime;
    }

    public void nop(String[] parts, PrintWriter fileWriter) {
        if (parts.length != 1) {
            fileWriter.println("ERROR: Erroneous command!");
            return;
        }

        LocalDateTime earliestTime = null;

        for (SmartDevice device : allDevices) {
            if (device.getSwitchTime() != null) {
                if (earliestTime == null || device.getSwitchTime().isBefore(earliestTime)) {
                    earliestTime = device.getSwitchTime();
                }
            }
        }

        if (earliestTime == null) {
            fileWriter.println("ERROR: There is nothing to switch!");
            return;
        }

        processTimeSkip(earliestTime);
    }
}
