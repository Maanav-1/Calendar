package calendar.controller;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import calendar.controller.FileInputSource;
import calendar.controller.InputSource;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

/**
 * Tests for the FileInputSource class.
 * Uses a TemporaryFolder to create real test files for I/O operations.
 */
public class FileInputSourceTest {
  @Rule
  public TemporaryFolder tempFolder = new TemporaryFolder();

  /**
   * Helper method to create a test file with specific content.
   *
   * @param fileName Desired name of the file to create.
   * @param content The string content to write to the file.
   * @return The created File object.
   * @throws IOException If an I/O error occurs.
   */
  private File createTestFile(String fileName, String content) throws IOException {
    File file = tempFolder.newFile(fileName);
    try (PrintWriter out = new PrintWriter(new FileWriter(file))) {
      out.print(content);
    }
    return file;
  }

  @Test
  public void testMultiLineFile() throws IOException {
    String content = "line 1\nline 2\nline 3";
    File testFile = createTestFile("commands.txt", content);
    try (InputSource source = new FileInputSource(testFile.getAbsolutePath())) {

      assertTrue("Should have first line", source.hasNextLine());
      assertEquals("line 1", source.readLine());

      assertTrue("Should have second line", source.hasNextLine());
      assertEquals("line 2", source.readLine());

      assertTrue("Should have third line", source.hasNextLine());
      assertEquals("line 3", source.readLine());

      assertFalse("Should be at end of file", source.hasNextLine());
      assertNull("Reading past end should return null", source.readLine());

      assertFalse("Should still be at end of file", source.hasNextLine());
      assertNull("Reading past end should still return null", source.readLine());
    }
  }

  @Test
  public void testSingleLineFile() throws IOException {
    String content = "the only line";
    File testFile = createTestFile("single.txt", content);
    try (InputSource source = new FileInputSource(testFile.getAbsolutePath())) {
      assertTrue(source.hasNextLine());
      assertEquals("the only line", source.readLine());
      assertFalse(source.hasNextLine());
      assertNull(source.readLine());
    }
  }

  @Test
  public void testEmptyFile() throws IOException {
    String content = "";
    File testFile = createTestFile("empty.txt", content);
    try (InputSource source = new FileInputSource(testFile.getAbsolutePath())) {
      assertFalse("Empty file should not have next line", source.hasNextLine());
      assertNull("Reading from empty file should return null", source.readLine());
    }
  }

  @Test
  public void testFileWithEmptyLines() throws IOException {
    String content = "line 1\n\nline 3";
    File testFile = createTestFile("empty_lines.txt", content);
    try (InputSource source = new FileInputSource(testFile.getAbsolutePath())) {
      assertTrue(source.hasNextLine());
      assertEquals("line 1", source.readLine());
      assertTrue(source.hasNextLine());
      assertEquals("", source.readLine());
      assertTrue(source.hasNextLine());
      assertEquals("line 3", source.readLine());
      assertFalse(source.hasNextLine());
    }
  }

  @Test
  public void testFileWithTrailingNewline() throws IOException {
    String content = "line 1\n";
    File testFile = createTestFile("trailing.txt", content);
    try (InputSource source = new FileInputSource(testFile.getAbsolutePath())) {
      assertTrue(source.hasNextLine());
      assertEquals("line 1", source.readLine());
      assertFalse(source.hasNextLine());
      assertNull(source.readLine());
    }
  }

  @Test(expected = IOException.class)
  public void testNonExistentFile() throws IOException {
    InputSource source = new FileInputSource("path/to/non/existent/file.txt");
    source.close();
  }

  @Test
  public void testCloseMethod() throws IOException {
    File testFile = createTestFile("test.txt", "data");
    InputSource source = new FileInputSource(testFile.getAbsolutePath());

    assertEquals("data", source.readLine());
    assertFalse(source.hasNextLine());
    source.close();
    source.close();
  }
}