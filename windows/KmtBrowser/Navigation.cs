namespace KmtBrowser;
public static class Navigation
{
    public const string Home = "https://kmt-home.invalid/home.html";
    public static bool IsWebUrl(string url) =>
        Uri.TryCreate(url, UriKind.Absolute, out var uri)
        && (uri.Scheme == Uri.UriSchemeHttp || uri.Scheme == Uri.UriSchemeHttps)
        && !string.IsNullOrEmpty(uri.Host);
    public static string? Resolve(string input)
    {
        var query = input.Trim();
        if (query.Length == 0) return Home;
        if (query.StartsWith("http://", StringComparison.OrdinalIgnoreCase)
            || query.StartsWith("https://", StringComparison.OrdinalIgnoreCase))
            return IsWebUrl(query) && !query.Any(char.IsWhiteSpace) ? query : null;
        if (!query.Any(char.IsWhiteSpace) && IsWebUrl("https://" + query)
            && (query.Contains('.') || query.StartsWith("localhost", StringComparison.OrdinalIgnoreCase)
                || query.StartsWith('[')))
            return "https://" + query;
        if (System.Text.RegularExpressions.Regex.IsMatch(query, @"^[a-zA-Z][a-zA-Z0-9+.-]*:")) return null;
        return "https://www.kmt.org.tw/search?q=" + Uri.EscapeDataString(query);
    }
}
