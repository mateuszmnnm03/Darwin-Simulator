//package agh.ics.oop;
//
//import agh.ics.oop.model.*;
//
//import org.junit.jupiter.api.Test;
//
//import java.util.List;
//
//import static org.junit.jupiter.api.Assertions.*;
//
//class SimulationTest {
//
//    @Test
//    void areAnimalsMovingCorrectly() {
//        // given
//        String[] args = {"f","f","f","f","f"};
//        List<MoveDirection> directions = OptionsParser.parser(List.of(args));
//        List<Vector2d> positions = List.of(new Vector2d(2, 0));
//
//        // when
//        RectangularMap map = new RectangularMap(4, 4);
//        ConsoleMapDisplay mapDisplay = new ConsoleMapDisplay();
//        map.addObserver(mapDisplay);
//        Simulation simulation = new Simulation(positions, directions, map);
//
//        simulation.run();
//
//        // then
//        assertEquals(new Vector2d(2, 4), simulation.getAnimals().get(0).getPosition());
//
//    }
//
//    @Test
//    void areBordersRespectedCorrectly() {
//        // given
//        String[] args = {"f", "f", "f", "r", "f", "f", "f"};
//        List<MoveDirection> directions = OptionsParser.parser(List.of(args));
//        List<Vector2d> positions = List.of(new Vector2d(3, 3));
//
//        // when
//        RectangularMap map = new RectangularMap(4, 4);
//        Simulation simulation = new Simulation(positions, directions, map);
//        simulation.run();
//
//        // then
//        assertEquals(new Vector2d(4, 4), simulation.getAnimals().get(0).getPosition());
//    }
//
//    @Test
//    void testCollisionHandling() {
//        // given
//        String[] args = {"f", "f", "r", "f"};
//        List<MoveDirection> directions = OptionsParser.parser(List.of(args));
//        List<Vector2d> positions = List.of(new Vector2d(2, 2), new Vector2d(2, 3));
//
//        // when
//        RectangularMap map = new RectangularMap(5, 5);
//        Simulation simulation = new Simulation(positions, directions, map);
//        simulation.run();
//
//        // then
//        assertEquals(new Vector2d(2, 2), simulation.getAnimals().get(0).getPosition());
//        assertEquals(new Vector2d(2, 5), simulation.getAnimals().get(1).getPosition());
//    }
//
//    @Test
//    void isInitialMapStateValid() {
//        // given
//        List<Vector2d> positions = List.of(new Vector2d(2, 2), new Vector2d(3, 3));
//        List<MoveDirection> directions = List.of();
//
//        // when
//        RectangularMap map = new RectangularMap(5, 5);
//        Simulation simulation = new Simulation(positions, directions, map);
//
//        // then
//        assertTrue(map.isOccupied(new Vector2d(2, 2)));
//        assertTrue(map.isOccupied(new Vector2d(3, 3)));
//    }
//
//    @Test
//    void isMapVisualRepresentationValid() {
//        // given
//        String[] args = {"f", "f", "r", "f"};
//        List<MoveDirection> directions = OptionsParser.parser(List.of(args));
//        List<Vector2d> positions = List.of(new Vector2d(2, 2));
//
//        // when
//        RectangularMap map = new RectangularMap(5, 5);
//        Simulation simulation = new Simulation(positions, directions, map);
//        simulation.run();
//
//        // then
//        String mapOutput = map.toString();
//        assertNotNull(mapOutput);
//        assertTrue(mapOutput.contains(">"));
//    }
//}
