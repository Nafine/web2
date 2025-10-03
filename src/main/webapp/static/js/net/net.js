function sendData(x, y, r) {
    return new Promise((resolve, reject) => {
        $.ajax({
            url: `main`,
            type: 'POST',
            contentType: 'application/json',
            dataType: 'json',
            data: JSON.stringify({x: x, y: y, r: r}),
            success: () => {
                addPoint(x, y);
                resolve();
            },
            error: (jqXHR, textStatus, errorThrown) => {
                console.log(`Error: ${jqXHR.responseText} ${textStatus}, ${errorThrown}`);
                alert(jqXHR.responseText);
                reject(errorThrown);
            }
        });
    });
}

function getPage(page, size = pageSize) {
    return new Promise((resolve, reject) => {
        $.ajax({
            url: `main?page=${page}&size=${size}`,
            type: 'GET',
            contentType: 'application/json',
            dataType: 'json',
            success: function (data) {
                const retrievedPage = {
                    page: page,
                    size: size,
                    hasBefore: data.hasBefore,
                    hasNext: data.hasNext,
                    dots: data.dots
                };
                resolve(retrievedPage);
            },
            error: function (jqXHR, textStatus, errorThrown) {
                reject(errorThrown);
            }
        });
    });
}

function clearContext() {
    return new Promise((resolve, reject) => {
        $.ajax({
            url: `main`,
            type: 'DELETE',
            success: function (data){
                console.log(data);
                resolve();
            },
            error: function (jqXHR, textStatus, errorThrown) {
                alert("Error clearing points.");
                reject(errorThrown);
            }
        });
    });
}

$(function () {
    $("#form").on("submit", function (e) {
        e.preventDefault();
        let x = parseFloat($('input[name="x"]').val());
        let y = parseFloat($('input[name="y"]').val());
        let r = parseFloat($('input[name="r"]').val());
        sendData(x, y, r).then(updateCurrent);
    })
})