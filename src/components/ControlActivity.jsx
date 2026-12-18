import React, { useState, useEffect } from "react";

export default function ControlActivity({
  currentLocation,
  updateStats,
  mapMode,
  money,
  setMoney,
  triggerTransition,
  isTransitioning,
  setKeys,
  inventory,
  setInventory,
}) {
  const dpadImage = "/assets/dpad.png";
  const [feedbackMsg, setFeedbackMsg] = useState("");

  useEffect(() => {
    if (!feedbackMsg) return;
    const timer = setTimeout(() => setFeedbackMsg(""), 2500);
    return () => clearTimeout(timer);
  }, [feedbackMsg]);

  const setDirectionKey = (direction, active) => {
    switch (direction) {
      case "dUp":
        setKeys((prev) => ({ ...prev, w: active, ArrowUp: active }));
        break;
      case "dDn":
        setKeys((prev) => ({ ...prev, s: active, ArrowDown: active }));
        break;
      case "dLt":
        setKeys((prev) => ({ ...prev, a: active, ArrowLeft: active }));
        break;
      case "dRt":
        setKeys((prev) => ({ ...prev, d: active, ArrowRight: active }));
        break;
      default:
        break;
    }
  };

  const handleActivityClick = (activityType) => {
    if (isTransitioning) return;

    switch (activityType) {
      case "home":
        updateStats("mapMode", "home");
        break;
      case "temple":
        updateStats("mapMode", "temple");
        break;
      case "riverpost":
        updateStats("mapMode", "riverPost");
        break;
      case "EnterGate":
        updateStats("mapMode", "gate");
        break;
      case "EnterHall":
        updateStats("mapMode", "hall");
        break;
      case "eat":
        updateStats("food", 20);
        updateStats("energy", 5);
        break;
      case "sleep":
        triggerTransition("/assets/tidur.gif", () => {
          updateStats("energy", 50);
          updateStats("mood", 10);
          updateStats("hygiene", -10);
        });
        break;
      case "Sword":
        triggerTransition("/assets/Sword.gif", () => {
          updateStats("mood", 5);
        });
        break;
      case "polish":
        triggerTransition("/assets/Sweep.gif", () => {
          updateStats("hygiene", -5);
          updateStats("energy", -5);
          updateStats("mood", 10);
          setMoney((prev) => prev + 100);
        });
        break;
      case "sit":
        triggerTransition("/assets/Chair.gif", () => {
          updateStats("mood", 5);
          updateStats("energy", 10);
          updateStats("hygiene", -5);
        });
        break;
      case "chores":
        triggerTransition("/assets/Sweep.gif", () => {
          updateStats("mood", -5);
          updateStats("energy", -20);
          updateStats("hygiene", -10);
          setMoney((prev) => prev + 200);
        });
        break;
      case "pray":
        triggerTransition("/assets/pray.gif", () => {
          updateStats("mood", 20);
          updateStats("energy", -5);
        });
        break;
      case "cook":
        triggerTransition("/assets/cook.gif", () => {
          updateStats("food", 20);
          updateStats("energy", -10);
          updateStats("hygiene", -5);
        });
        break;
      case "Nap":
        triggerTransition("/assets/tidur.gif", () => {
          updateStats("mood", 10);
          updateStats("energy", 10);
        });
        break;
      case "fish":
        triggerTransition("/assets/pancing.gif", () => {
          setInventory((prev) => ({
            ...prev,
            fish: (prev.fish || 0) + 1,
          }));
        });
        break;
      case "buy":
        if (money >= 500) {
          triggerTransition("/assets/trade.gif", () => {
            setMoney((prev) => prev - 500);
            setInventory((prev) => ({
              ...prev,
              drink: (prev.drink || 0) + 1,
              apple: (prev.apple || 0) + 1,
            }));
          });
        } else {
          setFeedbackMsg("Not enough money! Need $500 to buy items.");
        }
        break;
      case "sell":
        if ((inventory.fish || 0) > 0) {
          triggerTransition("/assets/trade.gif", () => {
            setInventory((prev) => ({
              ...prev,
              fish: Math.max(0, (prev.fish || 0) - 1),
            }));
            setMoney((prev) => prev + 100);
          });
        } else {
          setFeedbackMsg("You have no fish to sell!");
        }
        break;
      case "read":
        triggerTransition("/assets/Read.gif", () => {
          updateStats("mood", 10);
          updateStats("energy", -5);
        });
        break;
      case "wash":
        triggerTransition("/assets/shower.gif", () => {
          updateStats("hygiene", 20);
          updateStats("energy", -5);
          updateStats("mood", 5);
        });
        break;
      default:
        break;
    }
  };

  return (
    <div className="p-3 bg-white bg-opacity-75 rounded shadow h-100 position-relative control-panel-card">
      <div className="control-activities-section">
        <div className="d-flex w-100 align-items-center justify-content-between gap-2 mb-2">
          <h6 className="mb-0">Available Activities</h6>
          <div id="location-wrapper" className={`small text-nowrap ${currentLocation ? "" : "d-none"}`}>
            <i className="fas fa-map-marker-alt me-1 text-danger"></i>
            <span id="location-text" className="fw-semibold">{currentLocation}</span>
          </div>
        </div>

        {feedbackMsg && (
          <div className="alert alert-warning py-1 px-2 small mb-2" role="alert">
            {feedbackMsg}
          </div>
        )}

        <div id="activity-buttons" className="activity-buttons-box">
          <div id="actHome" className={`d-grid ${currentLocation === "Home" || mapMode === "home" ? "" : "d-none"}`}>
            {mapMode !== "home" && currentLocation === "Home" && (
              <button id="btnHomeEnt" className="btn btn-sm btn-primary mb-2" disabled={isTransitioning} onClick={() => handleActivityClick("home")}>Enter Home</button>
            )}
            {mapMode === "home" && currentLocation === "Exit Home" && (
              <button className="btn btn-sm btn-danger mb-2" disabled={isTransitioning} onClick={() => updateStats("mapMode", "world")}>Leave Home</button>
            )}
            {mapMode === "home" && currentLocation === "Bed" && (
              <>
                <button id="btnSleep" className="btn btn-sm btn-primary mb-2" disabled={isTransitioning} onClick={() => handleActivityClick("sleep")}>Sleep</button>
                <button id="btnBedPray" className="btn btn-sm btn-primary mb-2" disabled={isTransitioning} onClick={() => handleActivityClick("pray")}>Pray</button>
              </>
            )}
            {mapMode === "home" && currentLocation === "Drawer" && (
              <button id="btnDrawerChores" className="btn btn-sm btn-primary mb-2" disabled={isTransitioning} onClick={() => handleActivityClick("chores")}>Dust the Drawer</button>
            )}
            {mapMode === "home" && currentLocation === "Kitchen" && (
              <button id="btnCook" className="btn btn-sm btn-primary mb-2" disabled={isTransitioning} onClick={() => handleActivityClick("cook")}>Cook &amp; Eat</button>
            )}
          </div>

          <div id="actHall" className={`d-grid ${currentLocation === "Hall" || mapMode === "hall" ? "" : "d-none"}`}>
            {mapMode !== "hall" && currentLocation === "Hall" && (
              <button id="btnHallEnt" className="btn btn-sm btn-primary mb-2" disabled={isTransitioning} onClick={() => handleActivityClick("EnterHall")}>Enter Hall</button>
            )}
            {mapMode === "hall" && currentLocation === "ExitHall" && (
              <button className="btn btn-sm btn-danger mb-2" disabled={isTransitioning} onClick={() => updateStats("mapMode", "world")}>Leave Hall</button>
            )}
            {mapMode === "hall" && currentLocation === "Sword" && (
              <button id="btnSword" className="btn btn-sm btn-primary mb-2" disabled={isTransitioning} onClick={() => handleActivityClick("Sword")}>Admire Sword</button>
            )}
            {mapMode === "hall" && currentLocation === "Sofa" && (
              <button id="btnNap" className="btn btn-sm btn-primary mb-2" disabled={isTransitioning} onClick={() => handleActivityClick("Nap")}>Take a Nap</button>
            )}
          </div>

          <div id="actRiverPost" className={`d-grid ${currentLocation === "River Post" || mapMode === "riverPost" ? "" : "d-none"}`}>
            {mapMode !== "riverPost" && currentLocation === "River Post" && (
              <button id="btnEntRiverPost" className="btn btn-sm btn-primary mb-2" disabled={isTransitioning} onClick={() => handleActivityClick("riverpost")}>Enter River Post</button>
            )}
            {mapMode === "riverPost" && currentLocation === "Exit River Post" && (
              <button className="btn btn-sm btn-danger mb-2" disabled={isTransitioning} onClick={() => updateStats("mapMode", "world")}>Leave River Post</button>
            )}
            {mapMode === "riverPost" && currentLocation === "Fishing Spot" && (
              <button id="btnFish" className="btn btn-sm btn-primary mb-2" disabled={isTransitioning} onClick={() => handleActivityClick("fish")}>Fish</button>
            )}
            {mapMode === "riverPost" && currentLocation === "Store" && (
              <>
                <button id="btnBuy" className="btn btn-sm btn-primary mb-2" disabled={isTransitioning} onClick={() => handleActivityClick("buy")}>Buy Items! ($500)</button>
                <button id="btnSell" className="btn btn-sm btn-primary mb-2" disabled={isTransitioning} onClick={() => handleActivityClick("sell")}>Sell Fish! (+$100)</button>
              </>
            )}
          </div>

          <div id="actGate" className={`d-grid ${currentLocation === "Gate" || mapMode === "gate" ? "" : "d-none"}`}>
            {mapMode !== "gate" && currentLocation === "Gate" && (
              <button id="btnGateEnt" className="btn btn-sm btn-primary mb-2" disabled={isTransitioning} onClick={() => handleActivityClick("EnterGate")}>Enter Gate</button>
            )}
            {mapMode === "gate" && currentLocation === "ExitGate" && (
              <button className="btn btn-sm btn-danger mb-2" disabled={isTransitioning} onClick={() => updateStats("mapMode", "world")}>Leave Gate</button>
            )}
            {mapMode === "gate" && currentLocation === "Pillar" && (
              <button id="btnPolish" className="btn btn-sm btn-primary mb-2" disabled={isTransitioning} onClick={() => handleActivityClick("polish")}>Sweep Pillar</button>
            )}
            {mapMode === "gate" && currentLocation === "Bench" && (
              <button id="btnBench" className="btn btn-sm btn-primary mb-2" disabled={isTransitioning} onClick={() => handleActivityClick("sit")}>Sit on Bench</button>
            )}
            {mapMode === "gate" && currentLocation === "Bucket" && (
              <button id="btnWash" className="btn btn-sm btn-primary mb-2" disabled={isTransitioning} onClick={() => handleActivityClick("wash")}>Quick Rinse</button>
            )}
          </div>

          <div id="actTemple" className={`d-grid ${currentLocation === "Temple" || mapMode === "temple" ? "" : "d-none"}`}>
            {mapMode !== "temple" && currentLocation === "Temple" && (
              <button id="btnEntTemple" className="btn btn-sm btn-primary mb-2" disabled={isTransitioning} onClick={() => handleActivityClick("temple")}>Enter Temple</button>
            )}
            {mapMode === "temple" && currentLocation === "ExitTemp" && (
              <button className="btn btn-sm btn-danger mb-2" disabled={isTransitioning} onClick={() => updateStats("mapMode", "world")}>Leave Temple</button>
            )}
            {mapMode === "temple" && currentLocation === "Statue" && (
              <button id="btnStatue" className="btn btn-sm btn-primary mb-2" disabled={isTransitioning} onClick={() => handleActivityClick("pray")}>Pray</button>
            )}
            {mapMode === "temple" && currentLocation === "OldTable" && (
              <button id="btnOldTable" className="btn btn-sm btn-primary mb-2" disabled={isTransitioning} onClick={() => handleActivityClick("chores")}>Clean Table</button>
            )}
            {mapMode === "temple" && currentLocation === "Lectern" && (
              <button id="btnAltar" className="btn btn-sm btn-primary mb-2" disabled={isTransitioning} onClick={() => handleActivityClick("read")}>Read</button>
            )}
          </div>
        </div>
      </div>

      <div className="control-dpad-section">
        <div className="dpad-wrapper">
          <img src={dpadImage} alt="D-PAD" className="opacity-50" draggable={false} onContextMenu={(e) => e.preventDefault()} />
          <div className="dpad-grid">
            <button
              type="button"
              id="dUp"
              aria-label="Move Up"
              className="dpad dpad-btn dpad-up"
              onPointerDown={(e) => { e.preventDefault(); setDirectionKey("dUp", true); }}
              onPointerUp={() => setDirectionKey("dUp", false)}
              onPointerLeave={() => setDirectionKey("dUp", false)}
              onPointerCancel={() => setDirectionKey("dUp", false)}
              onContextMenu={(e) => e.preventDefault()}
            >
              <i className="fas fa-caret-up"></i>
            </button>
            <button
              type="button"
              id="dLt"
              aria-label="Move Left"
              className="dpad dpad-btn dpad-left"
              onPointerDown={(e) => { e.preventDefault(); setDirectionKey("dLt", true); }}
              onPointerUp={() => setDirectionKey("dLt", false)}
              onPointerLeave={() => setDirectionKey("dLt", false)}
              onPointerCancel={() => setDirectionKey("dLt", false)}
              onContextMenu={(e) => e.preventDefault()}
            >
              <i className="fas fa-caret-left"></i>
            </button>
            <button
              type="button"
              id="dRt"
              aria-label="Move Right"
              className="dpad dpad-btn dpad-right"
              onPointerDown={(e) => { e.preventDefault(); setDirectionKey("dRt", true); }}
              onPointerUp={() => setDirectionKey("dRt", false)}
              onPointerLeave={() => setDirectionKey("dRt", false)}
              onPointerCancel={() => setDirectionKey("dRt", false)}
              onContextMenu={(e) => e.preventDefault()}
            >
              <i className="fas fa-caret-right"></i>
            </button>
            <button
              type="button"
              id="dDn"
              aria-label="Move Down"
              className="dpad dpad-btn dpad-down"
              onPointerDown={(e) => { e.preventDefault(); setDirectionKey("dDn", true); }}
              onPointerUp={() => setDirectionKey("dDn", false)}
              onPointerLeave={() => setDirectionKey("dDn", false)}
              onPointerCancel={() => setDirectionKey("dDn", false)}
              onContextMenu={(e) => e.preventDefault()}
            >
              <i className="fas fa-caret-down"></i>
            </button>
          </div>
        </div>
      </div>
    </div>
  );
}