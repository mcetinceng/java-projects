import java.time.LocalDateTime;
import java.time.Duration;
import java.time.format.DateTimeFormatter;

/**
 * This abstract class collects all common attributes and methods.
 * Also, this class overrides compareTo method from Comparable interface for sorting the devices from their switchTime.
 */
public abstract class SmartDevice implements Comparable<SmartDevice> {
    /**
     * Represents the scheduled time for the device to automatically change its status (On/Off).
     * By default, it is null. According to the system rules, whenever the device's status is changed this value must be immediately reset to null.
     */
    private LocalDateTime switchTime = null;
    private String  deviceName;
    private boolean isSwitchedOn = false;
    public SmartDevice(String deviceName, boolean isSwitchedOn){
        setDeviceName(deviceName);
        setSwitchedOn(isSwitchedOn);

    }
    public SmartDevice(String deviceName){
        setDeviceName(deviceName);

    }

    public LocalDateTime getSwitchTime() {
        return switchTime;
    }

    public void setSwitchTime(LocalDateTime switchTime) {
        this.switchTime = switchTime;
    }

    public String getDeviceName() {
        return deviceName;
    }

    public void setDeviceName(String deviceName) {
        this.deviceName = deviceName;
    }

    public boolean isSwitchedOn() {
        return isSwitchedOn;
    }

    public void setSwitchedOn(boolean switchedOn) {
        this.isSwitchedOn = switchedOn;
        this.switchTime = null;
    }
    /**
     * Compares this smart device with another based on their switch times.
     * Devices with null switch times are considered the largest and sent to the end of the list.
     * If both devices have null switch times or exactly the same switch times, this method returns 0.
     * When two items are the same, it returns 0. This tells Java to keep them in their first position without moving them.
     * @param other the object to be compared.
     * @return a negative integer, zero, or a positive integer as this object is less than, equal to, or greater than the specified object.
     */
    @Override
    public int compareTo(SmartDevice other) {
        if (this.switchTime == null && other.switchTime == null) {
            return 0;
        }

        if (this.switchTime == null) {
            return 1;
        }

        if (other.switchTime == null) {
            return -1;
        }

        return this.switchTime.compareTo(other.switchTime);
    }

    public abstract String zReport();
}

/**
 * This class characterizes a SmartLamp object and determines the ranges of its attributes.
 */
class SmartLamp extends SmartDevice{
    private int kelvin = 4000;
    private int brightness = 100;

    public SmartLamp(String deviceName, boolean isSwitchedOn, int kelvin, int brightness){
        super(deviceName, isSwitchedOn);
        setKelvin(kelvin);
        setBrightness(brightness);
    }
    public SmartLamp(String deviceName, boolean isSwitchedOn){
        super(deviceName, isSwitchedOn);
    }
    public SmartLamp(String deviceName){
        super(deviceName);
    }

    public int getBrightness() {
        return brightness;
    }
    public int getKelvin() {
        return kelvin;
    }

    public void setBrightness(int brightness) {
        if(brightness <= 100 && brightness >= 0){
            this.brightness = brightness;
        }
        else{
            throw new NotInTheRange("ERROR: Brightness must be in range of 0%-100%!");
        }
    }

    public void setKelvin(int kelvin) {
        if(kelvin <= 6500 && kelvin >= 2000){
            this.kelvin = kelvin;
        }
        else{
            throw new NotInTheRange("ERROR: Kelvin value must be in range of 2000K-6500K!");
        }
    }


    @Override
    public String zReport() {
        String statusStr;
        if (isSwitchedOn()) statusStr = "on";
        else statusStr = "off";
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH:mm:ss");
        String timeStr;
        if (getSwitchTime() == null) timeStr = "null";
        else timeStr = getSwitchTime().format(formatter);

        return String.format("Smart Lamp %s is %s and its kelvin value is %dK with %d%% brightness, and its time to switch its status is %s.", getDeviceName(), statusStr, getKelvin(), getBrightness(), timeStr);
    }
}

/**
 * This class characterizes a SmartPlug object and determines the range of ampere.
 * Also, it calculates the total energy consumption with the help of the formula (E = V*I*T).
 * Calculation was done by updateEnergy method.
 */
class SmartPlug extends SmartDevice{
    private int volt = 220;
    private double ampere;
    private boolean isPlugIn = false;
    private LocalDateTime lastOperationTime;
    private double totalEnergyConsumption = 0.0;


    public SmartPlug(String deviceName, boolean isSwitchedOn, double ampere) throws Exception {
        super(deviceName, isSwitchedOn);
        setAmpere(ampere);
    }
    public SmartPlug(String deviceName, boolean isSwitchedOn){
        super(deviceName, isSwitchedOn);
    }
    public SmartPlug(String deviceName){
        super(deviceName);
    }

    @Override
    public String zReport() {
        String statusStr;
        if (isSwitchedOn()) statusStr = "on";
        else statusStr = "off";
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH:mm:ss");
        String timeStr;
        if (getSwitchTime() == null) timeStr = "null";
        else timeStr = getSwitchTime().format(formatter);

        return String.format(java.util.Locale.ENGLISH, "Smart Plug %s is %s and consumed %.2fW so far (excluding present usage), and its time to switch its status is %s.", getDeviceName(), statusStr, getTotalEnergyConsumption(), timeStr);
    }

    public double getAmpere() {
        return ampere;
    }

    public boolean isPlugIn() {
        return isPlugIn;
    }

    public int getVolt() {
        return volt;
    }

    public LocalDateTime getLastOperationTime() {
        return lastOperationTime;
    }

    public void setPlugIn(boolean plugIn) {
        isPlugIn = plugIn;
    }

    public void setAmpere(double ampere) throws Exception {
        if (ampere > 0){
            this.ampere = ampere;
        }
        else {
            throw new Exception("ERROR: Ampere value must be a positive number!");
        }
    }

    public void setVolt(int volt) {
        this.volt = volt;
    }

    public void setLastOperationTime(LocalDateTime lastOperationTime) {
        this.lastOperationTime = lastOperationTime;
    }

    public double getTotalEnergyConsumption() {
        return totalEnergyConsumption;
    }

    public void setTotalEnergyConsumption() {

    }

    /**
     * Basically, this method finds the energy consumption of SmartPlug and adds it to totalEnergyConsumption.
     * minutesPassed is defined as double and the time difference is calculated in seconds then divided by 60 to prevent decimal loss that occurs with .toMinutes().
     * @param currentTime is given argument from SmartHomeSystem, it is current time and updateEnergy method finds the time elapsed from currentTime to lastOperationTime.
     */
    public void updateEnergy(LocalDateTime currentTime) {
        if (this.isSwitchedOn() && this.isPlugIn() && this.getLastOperationTime() != null) {
            double minutesPassed = (double) Duration.between(this.getLastOperationTime(), currentTime).getSeconds() / 60;
            double hoursPassed = minutesPassed / 60.0;
            this.totalEnergyConsumption += (this.volt * this.ampere * hoursPassed);
        }
        this.setLastOperationTime(currentTime);
    }
}

/**
 * This class characterizes a SmartCamera object and determines the range of MegaByte per minute value.
 * Also, it calculates the total storage value with the help of the formula (Storage = megaBytePM * T)
 * Calculation was done by updateStorage method.
 */
class SmartCamera extends SmartDevice{
    private double totalStorage = 0.0;
    private LocalDateTime lastOperationTime;
    private double megaBytePM;
    public SmartCamera(String deviceName, double megaBytePM, boolean isSwitchedOn){
        super(deviceName, isSwitchedOn);
        setMegaBytePM(megaBytePM);
    }
    public SmartCamera(String deviceName, double megaBytePM){
        super(deviceName);
        setMegaBytePM(megaBytePM);
    }

    public double getMegaBytePM() {
        return megaBytePM;
    }
    public void setMegaBytePM(double megaBytePM){
        if (megaBytePM > 0){
            this.megaBytePM = megaBytePM;
        }
        else {
            throw new NotInTheRange("ERROR: Megabyte value must be a positive number!");
        }
    }

    public double getTotalStorage() {
        return totalStorage;
    }

    public void setTotalStorage() {
    }

    public LocalDateTime getLastOperationTime() {
        return lastOperationTime;
    }

    public void setLastOperationTime(LocalDateTime lastOperationTime) {
        this.lastOperationTime = lastOperationTime;
    }

    @Override
    public String zReport() {
        String statusStr;
        if (isSwitchedOn()) statusStr = "on";
        else statusStr = "off";
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH:mm:ss");
        String timeStr;
        if (getSwitchTime() == null) timeStr = "null";
        else timeStr = getSwitchTime().format(formatter);

        return String.format(java.util.Locale.ENGLISH, "Smart Camera %s is %s and used %.2f MB of storage so far (excluding present usage), and its time to switch its status is %s.", getDeviceName(), statusStr, getTotalStorage(), timeStr);
    }
    /**
     * Basically, this method finds the storage of SmartCamera and adds it to totalStorage.
     * minutesPassed is defined as double and the time difference is calculated in seconds then divided by 60 to prevent decimal loss that occurs with .toMinutes().
     * @param currentTime is given argument from SmartHomeSystem, it is current time and updateStorage method finds the time elapsed from currentTime to lastOperationTime.
     */
    public void updateStorage(LocalDateTime currentTime) {
        if (this.isSwitchedOn() && this.getLastOperationTime() != null) {
            double minutesPassed = (double) Duration.between(this.getLastOperationTime(), currentTime).getSeconds() / 60;
            this.totalStorage += minutesPassed * this.megaBytePM;
        }
        this.setLastOperationTime(currentTime);
    }
}

/**
 * This class characterizes a SmartColorLamp -it is a subclass of SmartLamp- and determines the range of its color code.
 */
class SmartColorLamp extends SmartLamp{
    private Integer colorCode;
    private boolean isColorMode = false;

    public SmartColorLamp(String deviceName, boolean isSwitchedOn, int kelvin, int brightness) {
        super(deviceName, isSwitchedOn, kelvin , brightness);
        isColorMode = false;
    }
    public SmartColorLamp(String deviceName, boolean isSwitchedOn, Integer colorCode, int brightness) {
        super(deviceName, isSwitchedOn);
        setColorCode(colorCode);
        this.setBrightness(brightness);
    }
    public SmartColorLamp(String deviceName, boolean isSwitchedOn) {
        super(deviceName, isSwitchedOn);
    }
    public SmartColorLamp(String deviceName) {
        super(deviceName);
    }

    public Integer getColorCode(){
        return colorCode;
    }

    public void setColorCode(int colorCode) {
        if(colorCode <= 0xFFFFFF && colorCode >= 0x000000){
            this.colorCode = colorCode;
            isColorMode = true;
        }
        else {
            throw new NotInTheRange("ERROR: Color code value must be in range of 0x0-0xFFFFFF!");
        }
    }

    @Override
    public void setKelvin(int kelvin){
        super.setKelvin(kelvin);
        isColorMode = false;
    }

    @Override
    public String zReport(){
        String statusStr;
        if (isSwitchedOn()) statusStr = "on";
        else statusStr = "off";
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH:mm:ss");
        String timeStr;
        if (getSwitchTime() == null) timeStr = "null";
        else timeStr = getSwitchTime().format(formatter);

        String colorValueStr;
        if (isColorMode) colorValueStr = String.format("0x%06X", colorCode);
        else colorValueStr = getKelvin() + "K";

        return String.format("Smart Color Lamp %s is %s and its color value is %s with %d%% brightness, and its time to switch its status is %s.", getDeviceName(), statusStr, colorValueStr, getBrightness(), timeStr);
    }
}

/**
 * Attributes of smart devices have borders and if the given input is not in the wanted bounds, then this exception will be thrown with its message.
 */
class NotInTheRange extends RuntimeException{
    public NotInTheRange(String message){
        super(message);
    }
}