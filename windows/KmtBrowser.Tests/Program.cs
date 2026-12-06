using KmtBrowser;
static void Equal(string? expected, string? actual)
{
    if (expected != actual) throw new Exception($"Expected '{expected}', got '{actual}'");
}
Equal(Navigation.Home, Navigation.Resolve("  "));
Equal("https://example.com/path?q=a", Navigation.Resolve("example.com/path?q=a"));
Equal("HTTP://example.com", Navigation.Resolve("HTTP://example.com"));
Equal("https://localhost:8080", Navigation.Resolve("localhost:8080"));
Equal("https://www.kmt.org.tw/search?q=%E6%B0%91%E6%AC%8A%20%26%20a", Navigation.Resolve("民權 & a"));
Equal(null, Navigation.Resolve("javascript:alert(1)"));
Equal(null, Navigation.Resolve("file:///etc/passwd"));
Equal(null, Navigation.Resolve("https://"));
Equal(null, Navigation.Resolve("https://example.com/a b"));
Console.WriteLine("9 navigation checks passed.");
