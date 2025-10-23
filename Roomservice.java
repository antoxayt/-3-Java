import java.util.Random;

// 1. Создание класса Room
abstract class Room {
    private int roomNumber;
    private int maxPeople;
    private int pricePerNight;
    private boolean isBooked;
    
    // 2. Конструкторы
    public Room(int roomNumber, int maxPeople, int pricePerNight, boolean isBooked) {
        this.roomNumber = roomNumber;
        this.maxPeople = maxPeople;
        this.pricePerNight = pricePerNight;
        this.isBooked = isBooked;
    }
    
    public Room(int roomNumber, int pricePerNight) {
        this(roomNumber, generateRandomMaxPeople(), pricePerNight, false);
    }
    
    // Генерация случайного количества человек
    private static int generateRandomMaxPeople() {
        Random random = new Random();
        return random.nextInt(4) + 1; // от 1 до 4 человек
    }
    
    // Геттеры и сеттеры
    public int getRoomNumber() {
        return roomNumber;
    }
    
    public int getMaxPeople() {
        return maxPeople;
    }
    
    public int getPricePerNight() {
        return pricePerNight;
    }
    
    public boolean isBooked() {
        return isBooked;
    }
    
    public void setBooked(boolean booked) {
        isBooked = booked;
    }
    
    @Override
    public String toString() {
        return "Room{" +
                "roomNumber=" + roomNumber +
                ", maxPeople=" + maxPeople +
                ", pricePerNight=" + pricePerNight +
                ", isBooked=" + isBooked +
                '}';
    }
}

// 3. Иерархия наследования
class StandardRoom extends Room {
    public StandardRoom(int roomNumber, int maxPeople, int pricePerNight, boolean isBooked) {
        super(roomNumber, maxPeople, pricePerNight, isBooked);
    }
    
    public StandardRoom(int roomNumber, int pricePerNight) {
        super(roomNumber, pricePerNight);
    }
}

// 4. Запрещаем создание объектов ProRoom (делаем абстрактным)
abstract class ProRoom extends Room {
    public ProRoom(int roomNumber, int maxPeople, int pricePerNight, boolean isBooked) {
        super(roomNumber, maxPeople, pricePerNight, isBooked);
    }
    
    public ProRoom(int roomNumber, int pricePerNight) {
        super(roomNumber, pricePerNight);
    }
}

class LuxuryRoom extends ProRoom {
    public LuxuryRoom(int roomNumber, int maxPeople, int pricePerNight, boolean isBooked) {
        super(roomNumber, maxPeople, pricePerNight, isBooked);
    }
    
    public LuxuryRoom(int roomNumber, int pricePerNight) {
        super(roomNumber, pricePerNight);
    }
}

// 5. Интерфейс RoomService с дженериком
interface RoomService<T extends Room> {
    void clean(T room);
    void book(T room);
    void release(T room);
}

// 8. Пользовательская непроверяемая ошибка
class RoomAlreadyBookedException extends RuntimeException {
    public RoomAlreadyBookedException(String message) {
        super(message);
    }
    
    public RoomAlreadyBookedException(String message, Throwable cause) {
        super(message, cause);
    }
}

// 6. Класс, реализующий интерфейс RoomService
class HotelRoomService<T extends Room> implements RoomService<T> {
    
    // 7. Реализация методов интерфейса
    
    @Override
    public void clean(T room) {
        System.out.println("Комната №" + room.getRoomNumber() + " убрана");
    }
    
    @Override
    public void book(T room) {
        if (room.isBooked()) {
            throw new RoomAlreadyBookedException(
                "Нельзя забронировать комнату №" + room.getRoomNumber() + " - она уже занята!"
            );
        }
        room.setBooked(true);
        System.out.println("Комната №" + room.getRoomNumber() + " успешно забронирована");
    }
    
    @Override
    public void release(T room) {
        room.setBooked(false);
        System.out.println("Комната №" + room.getRoomNumber() + " освобождена");
    }
}

// 9. Тестирование
public class Main {
    public static void main(String[] args) {
        // Создаем сервис для работы с комнатами
        HotelRoomService<Room> roomService = new HotelRoomService<>();
        
        // Создаем различные типы комнат
        StandardRoom standardRoom = new StandardRoom(101, 1000);
        LuxuryRoom luxuryRoom = new LuxuryRoom(201, 5000);
        
        System.out.println("=== Начальное состояние ===");
        System.out.println(standardRoom);
        System.out.println(luxuryRoom);
        
        System.out.println("\n=== Тестирование сервиса ===");
        
        // Тестируем бронирование
        try {
            roomService.book(standardRoom);
            roomService.book(luxuryRoom);
        } catch (RoomAlreadyBookedException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
        
        System.out.println("\n=== После бронирования ===");
        System.out.println(standardRoom);
        System.out.println(luxuryRoom);
        
        // Пытаемся забронировать уже занятый номер
        System.out.println("\n=== Попытка повторного бронирования ===");
        try {
            roomService.book(standardRoom);
        } catch (RoomAlreadyBookedException e) {
            System.out.println("Поймана ошибка: " + e.getMessage());
        }
        
        // Освобождаем комнаты
        System.out.println("\n=== Освобождение комнат ===");
        roomService.release(standardRoom);
        roomService.release(luxuryRoom);
        
        // Убираем комнаты
        System.out.println("\n=== Уборка комнат ===");
        roomService.clean(standardRoom);
        roomService.clean(luxuryRoom);
        
        System.out.println("\n=== Финальное состояние ===");
        System.out.println(standardRoom);
        System.out.println(luxuryRoom);
        
        // Демонстрация работы с разными типами через один сервис
        System.out.println("\n=== Демонстрация полиморфизма ===");
        testRoomServiceWithDifferentTypes();
    }
    
    public static void testRoomServiceWithDifferentTypes() {
        // Создаем отдельные сервисы для каждого типа
        HotelRoomService<StandardRoom> standardService = new HotelRoomService<>();
        HotelRoomService<LuxuryRoom> luxuryService = new HotelRoomService<>();
        
        StandardRoom stdRoom = new StandardRoom(301, 1200);
        LuxuryRoom luxRoom = new LuxuryRoom(401, 8000);
        
        // Работаем с каждым типом через соответствующий сервис
        standardService.book(stdRoom);
        luxuryService.book(luxRoom);
        
        standardService.clean(stdRoom);
        luxuryService.clean(luxRoom);
        
        standardService.release(stdRoom);
        luxuryService.release(luxRoom);
    }
}