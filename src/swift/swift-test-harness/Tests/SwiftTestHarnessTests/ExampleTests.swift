import Foundation
import KmpyPythonDotenv
#if canImport(Testing)
import Testing

@Suite("KmpyPythonDotenv Swift Export Tests")
struct KmpyPythonDotenvExportTests {
    @Test("python-dotenv version, variables, and parser types work via Swift Export")
    func testDotenvExports() throws {
        let ver = ExportedKotlinPackages.io.github.kotlinmania.dotenv.version
        #expect(ver == "1.2.4")

        let lit = ExportedKotlinPackages.io.github.kotlinmania.dotenv.Literal(value: "hello")
        #expect(lit.resolve(env: [:]) == "hello")

        let variable = ExportedKotlinPackages.io.github.kotlinmania.dotenv.Variable(name: "PORT", default: "8080")
        #expect(variable.resolve(env: [:]) == "8080")
        #expect(variable.resolve(env: ["PORT": "3000"]) == "3000")

        let orig = ExportedKotlinPackages.io.github.kotlinmania.dotenv.Original(string: "A=1\n", line: 1)
        let binding = ExportedKotlinPackages.io.github.kotlinmania.dotenv.Binding(
            key: "A",
            value: "1",
            original: orig,
            error: false
        )
        #expect(binding.key == "A")
        #expect(binding.value == "1")
        #expect(binding.original.line == 1)
        #expect(!binding.error)
    }
}
#elseif canImport(XCTest)
import XCTest

final class KmpyPythonDotenvExportTests: XCTestCase {
    func testDotenvExports() throws {
        let ver = ExportedKotlinPackages.io.github.kotlinmania.dotenv.version
        XCTAssertEqual(ver, "1.2.4")

        let lit = ExportedKotlinPackages.io.github.kotlinmania.dotenv.Literal(value: "hello")
        XCTAssertEqual(lit.resolve(env: [:]), "hello")

        let variable = ExportedKotlinPackages.io.github.kotlinmania.dotenv.Variable(name: "PORT", default: "8080")
        XCTAssertEqual(variable.resolve(env: [:]), "8080")
        XCTAssertEqual(variable.resolve(env: ["PORT": "3000"]), "3000")

        let orig = ExportedKotlinPackages.io.github.kotlinmania.dotenv.Original(string: "A=1\n", line: 1)
        let binding = ExportedKotlinPackages.io.github.kotlinmania.dotenv.Binding(
            key: "A",
            value: "1",
            original: orig,
            error: false
        )
        XCTAssertEqual(binding.key, "A")
        XCTAssertEqual(binding.value, "1")
        XCTAssertEqual(binding.original.line, 1)
        XCTAssertFalse(binding.error)
    }
}
#endif
